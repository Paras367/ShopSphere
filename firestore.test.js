const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

function pastDate(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
}

function futureDate(offsetMs = 60000) {
  return new Date(Date.now() + offsetMs);
}

// --- 1. Unauthenticated Denials Across Every Collection ---
test("Unauthenticated users cannot read or write any ShopSphere path", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = pastDate();

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      name: "Alice",
      email: "alice@example.com",
      phone: "",
      memberSince: "Member since 2026",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("cartItems").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("wishlist").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("addresses").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("orders").get());
  await assertFails(unauthDb.collection("otherCollection").doc("doc1").get());
});

// --- 2. User Profile (/users/{userId}) ---
test("User profile: owner create, partial update, cross-user denial, and immutable guards", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(10000);

  // Create without optional photoUrl (matches .filterValues { it != null })
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      name: "Alice Doe",
      email: "alice@example.com",
      phone: "+91 98765 43210",
      memberSince: "Member since 2026",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial profile update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      name: "Alice Updated",
      phone: "+91 99999 00000",
      updatedAt: pastDate(1000),
    })
  );

  // Cross-user read/write blocked (PII isolation)
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      name: "Hijacked",
      updatedAt: pastDate(1000),
    })
  );

  // Reject ghost field / @DocumentId id field
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      id: BOB_UID,
      userId: BOB_UID,
      name: "Bob",
      email: "bob@example.com",
      phone: "",
      memberSince: "Member since 2026",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject immutable createdAt / memberSince mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      memberSince: "Member since 1999",
      updatedAt: pastDate(500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      name: "Alice Future",
      updatedAt: futureDate(),
    })
  );

  // Reject oversized name
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      name: "A".repeat(101),
      updatedAt: pastDate(500),
    })
  );
});

// --- 3. Cart Items (/users/{userId}/cartItems/{cartKey}) ---
test("Cart items: create, quantity update, list empty/populated, delete, and bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const cartKey = "elec_01__Matte_Black__Standard";
  const created = pastDate(10000);

  // Empty subcollection list must succeed (no existing() in allow list)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cartItems").get()
  );

  // Valid create matching CartRepository.addToCart
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cartItems").doc(cartKey).set({
      userId: ALICE_UID,
      productId: "elec_01",
      quantity: 2,
      selectedColor: "Matte Black",
      selectedSize: "Standard",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid quantity update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cartItems").doc(cartKey).update({
      quantity: 3,
      updatedAt: pastDate(1000),
    })
  );

  // Invalid quantity bounds
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("cartItems").doc(cartKey).update({
      quantity: 0,
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("cartItems").doc(cartKey).update({
      quantity: 100,
      updatedAt: pastDate(500),
    })
  );

  // Immutable productId cannot be changed
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("cartItems").doc(cartKey).update({
      productId: "elec_02",
      updatedAt: pastDate(500),
    })
  );

  // Cross-user read/list/delete denied
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("cartItems").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("cartItems").doc(cartKey).delete()
  );

  // Owner delete succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cartItems").doc(cartKey).delete()
  );
});

// --- 4. Wishlist (/users/{userId}/wishlist/{productId}) ---
test("Wishlist: owner create/list/delete, update blocked, productId mismatch rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("wishlist").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("wishlist").doc("fash_01").set({
      userId: ALICE_UID,
      productId: "fash_01",
      createdAt: pastDate(5000),
    })
  );

  // Mismatched document ID vs productId field fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("wishlist").doc("fash_02").set({
      userId: ALICE_UID,
      productId: "fash_01",
      createdAt: pastDate(5000),
    })
  );

  // Updates are disallowed
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("wishlist").doc("fash_01").update({
      productId: "fash_02",
    })
  );

  // Cross-user blocked
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("wishlist").doc("fash_01").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("wishlist").doc("fash_01").delete()
  );
});

// --- 5. Addresses (/users/{userId}/addresses/{addressId}) ---
test("Addresses: defaultAddress boolean field, partial update, cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("addresses").doc("addr_1").set({
      userId: ALICE_UID,
      fullName: "Alice Doe",
      phone: "+91 98765 43210",
      street: "42 MG Road",
      city: "Bengaluru",
      state: "Karnataka",
      postalCode: "560001",
      label: "Home",
      defaultAddress: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update flipping defaultAddress (mirrors setDefaultAddress)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("addresses").doc("addr_1").update({
      defaultAddress: false,
      updatedAt: pastDate(1000),
    })
  );

  // Legacy isDefault key rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("addresses").doc("addr_2").set({
      userId: ALICE_UID,
      fullName: "Alice Doe",
      phone: "+91 98765 43210",
      street: "42 MG Road",
      city: "Bengaluru",
      state: "Karnataka",
      postalCode: "560001",
      label: "Work",
      isDefault: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Cross-user read denied
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("addresses").doc("addr_1").get()
  );
});

// --- 6. Orders (/users/{userId}/orders/{orderId}) ---
test("Orders: native item list create, orderBy createdAt query, immutable update/delete denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(8000);
  const orderId = "SS-12345-678";

  const orderPayload = {
    userId: ALICE_UID,
    formattedDate: "30 Dec 2026, 09:30 PM",
    items: [
      {
        productId: "elec_01",
        productName: "AeroPulse Pro ANC Headphones",
        brand: "SonicLab",
        imageUrl: "https://images.unsplash.com/photo-1505740420928-5e560c06d30e",
        unitPrice: 4999,
        quantity: 1,
        selectedColor: "Matte Black",
        selectedSize: "Standard",
      },
    ],
    addressSummary: "Alice Doe • 42 MG Road, Bengaluru, Karnataka - 560001 (+91 98765 43210)",
    paymentMethod: "UPI_DEMO",
    subtotal: 6999,
    discount: 2000,
    deliveryCharge: 0,
    totalAmount: 4999,
    status: "CONFIRMED",
    createdAt: created,
    updatedAt: created,
  };

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc(orderId).set(orderPayload)
  );

  // Mirror exact OrderRepository.observeOrders() query
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("orders")
      .orderBy("createdAt", "desc")
      .get()
  );

  // Tampering / deleting orders is strictly forbidden
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc(orderId).update({
      status: "DELIVERED",
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc(orderId).delete()
  );

  // Invalid enum or JSON string items rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("SS-99999-111").set({
      ...orderPayload,
      paymentMethod: "CRYPTO",
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("SS-99999-222").set({
      ...orderPayload,
      items: "[]",
    })
  );

  // Cross-user read denied
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("orders").doc(orderId).get()
  );
});
