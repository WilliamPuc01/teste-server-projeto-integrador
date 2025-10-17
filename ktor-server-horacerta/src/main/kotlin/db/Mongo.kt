package db

import model.Medication
import com.mongodb.ConnectionString
import kotlinx.coroutines.runBlocking
import org.litote.kmongo.coroutine.*
import org.litote.kmongo.reactivestreams.KMongo


object Mongo {
    private lateinit var client: CoroutineClient
    lateinit var db: CoroutineDatabase
        private set

    // coleções que vamos usar já tipadas
    lateinit var medications: CoroutineCollection<Medication>
        private set

    fun init() = runBlocking {
        try {
            val uri = System.getenv("MONGO_URI") ?: "mongodb://localhost:27017"
            val dbName = System.getenv("MONGO_DB") ?: "horacerta"

            client = KMongo.createClient(ConnectionString(uri)).coroutine
            db = client.getDatabase(dbName)
            medications = db.getCollection("medications")
            medications.createIndex("{ elderId: 1 }")

            println("✅ Mongo conectado em $uri/$dbName")
        } catch (e: Exception) {
            println("❌ Erro ao conectar com Mongo: ${e.message}")
            e.printStackTrace()
        }
    }
}