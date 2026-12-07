package cl.kaiju.appkaiju.data.dao

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import cl.kaiju.appkaiju.model.movimiento.Movimiento
import cl.kaiju.appkaiju.model.producto.Producto

@Database(
    entities = [Producto::class, Movimiento::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun productoDao(): ProductoDao

    abstract fun movimientoDao(): MovimientoDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS movimientos (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        skuProducto TEXT NOT NULL,
                        tipo TEXT NOT NULL,
                        cantidad INTEGER NOT NULL,
                        motivo TEXT NOT NULL,
                        fecha INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        // 2 -> 3: se elimina la columna redundante "stock" de productos y se agrega
        // "usuario" a movimientos (RN-05). Se recrean las dos tablas.
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE productos_nueva (
                        sku TEXT NOT NULL PRIMARY KEY,
                        nombre TEXT NOT NULL,
                        categoria TEXT NOT NULL,
                        precio REAL NOT NULL,
                        cantidadDisponible INTEGER NOT NULL,
                        stockMinimo INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO productos_nueva (sku, nombre, categoria, precio, cantidadDisponible, stockMinimo)
                    SELECT sku, nombre, categoria, precio, cantidadDisponible, stockMinimo FROM productos
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE productos")
                db.execSQL("ALTER TABLE productos_nueva RENAME TO productos")

                db.execSQL(
                    """
                    CREATE TABLE movimientos_nueva (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        skuProducto TEXT NOT NULL,
                        tipo TEXT NOT NULL,
                        cantidad INTEGER NOT NULL,
                        motivo TEXT NOT NULL,
                        usuario TEXT NOT NULL,
                        fecha INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO movimientos_nueva (id, skuProducto, tipo, cantidad, motivo, usuario, fecha)
                    SELECT id, skuProducto, tipo, cantidad, motivo, 'Sin registro', fecha FROM movimientos
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE movimientos")
                db.execSQL("ALTER TABLE movimientos_nueva RENAME TO movimientos")
            }
        }

        // Única fuente de datos iniciales (antes también se sembraba en el repositorio y
        // los dos inserts podían chocar). Se ejecuta síncrono al crear la BD.
        private val DATOS_INICIALES = object : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                val ahora = System.currentTimeMillis()
                val semilla = listOf(
                    arrayOf<Any>("SKU-101", "Polera Roja Kaiju", "Ropa", 15000.0, 18, 5),
                    arrayOf<Any>("SKU-102", "Polera Azul Kaiju", "Ropa", 16000.0, 3, 5),
                    arrayOf<Any>("SKU-103", "Polera Blanca Kaiju", "Ropa", 17000.0, 0, 10),
                    arrayOf<Any>("SKU-104", "Polera Verde Kaiju", "Ropa", 18000.0, 12, 4),
                    arrayOf<Any>("SKU-105", "Polera Morada Kaiju", "Ropa", 19000.0, 2, 8)
                )
                semilla.forEach { p ->
                    db.execSQL(
                        "INSERT INTO productos (sku, nombre, categoria, precio, cantidadDisponible, stockMinimo) VALUES (?, ?, ?, ?, ?, ?)",
                        p
                    )
                    if ((p[4] as Int) > 0) {
                        db.execSQL(
                            "INSERT INTO movimientos (skuProducto, tipo, cantidad, motivo, usuario, fecha) VALUES (?, 'Entrada', ?, 'Stock inicial', 'Sistema', ?)",
                            arrayOf<Any>(p[0], p[4], ahora)
                        )
                    }
                }
            }
        }

        fun obtenerInstancia(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "kaiju_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .addCallback(DATOS_INICIALES)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
