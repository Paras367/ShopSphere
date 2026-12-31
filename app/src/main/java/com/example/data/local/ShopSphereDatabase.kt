package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities =
    [
      CartItemEntity::class,
      WishlistEntity::class,
      OrderEntity::class,
      AddressEntity::class,
      UserEntity::class,
      RecentSearchEntity::class,
      RecentlyViewedEntity::class,
    ],
  version = 1,
  exportSchema = false,
)
abstract class ShopSphereDatabase : RoomDatabase() {
  abstract fun cartDao(): CartDao

  abstract fun wishlistDao(): WishlistDao

  abstract fun orderDao(): OrderDao

  abstract fun addressDao(): AddressDao

  abstract fun userDao(): UserDao

  abstract fun searchDao(): SearchDao

  abstract fun recentlyViewedDao(): RecentlyViewedDao

  companion object {
    @Volatile private var INSTANCE: ShopSphereDatabase? = null

    fun getInstance(context: Context): ShopSphereDatabase {
      return INSTANCE
        ?: synchronized(this) {
          val instance =
            Room.databaseBuilder(
                context.applicationContext,
                ShopSphereDatabase::class.java,
                "shopsphere_database",
              )
              .fallbackToDestructiveMigration(dropAllTables = true)
              .build()
          INSTANCE = instance
          instance
        }
    }
  }
}
