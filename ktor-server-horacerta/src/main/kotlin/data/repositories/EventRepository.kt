package data.repositories



import data.mongo.MongoModule
import domain.Event

class EventRepository {
    private val col = MongoModule.events()

    suspend fun insert(ev: Event) {
        col.insertOne(ev)
    }
}