package data.mongo
import com.mongodb.ConnectionString
import com.mongodb.MongoClientSettings
import com.mongodb.client.model.Indexes
import com.mongodb.kotlin.client.coroutine.MongoClient
import com.mongodb.kotlin.client.coroutine.MongoCollection
import com.mongodb.kotlin.client.coroutine.MongoDatabase
import config.env
import kotlinx.coroutines.runBlocking
import domain.Event

object MongoModule {
    lateinit var client: MongoClient
    lateinit var db: MongoDatabase

    fun init() {
        val uri = env("MONGO_URI", "mongodb://localhost:27017")
        client = MongoClient.create(
            MongoClientSettings.builder()
                .applyConnectionString(ConnectionString(uri))
                .build()
        )
        db = client.getDatabase("horacerta")

        // índices básicos (sincronia via runBlocking só na inicialização)
        runBlocking {
            // índice por timestamp na coleção events
            events().createIndex(Indexes.ascending("ts"))
        }
    }

    fun events(): MongoCollection<Event> =
        db.getCollection("events")
}