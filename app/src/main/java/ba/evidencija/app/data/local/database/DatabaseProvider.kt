package ba.evidencija.app.data.local.database


import android.content.Context
import androidx.room.Room



object DatabaseProvider {


    @Volatile
    private var INSTANCE: EvidencijaDatabase? = null



    fun getDatabase(
        context: Context
    ): EvidencijaDatabase {


        return INSTANCE ?: synchronized(this){


            val instance =
                Room.databaseBuilder(

                    context.applicationContext,

                    EvidencijaDatabase::class.java,

                    "evidencija_database"

                )
                    .fallbackToDestructiveMigration()
                    .build()



            INSTANCE = instance


            instance

        }


    }


}