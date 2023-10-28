package com.team201.project.server

import com.mongodb.kotlin.client.coroutine.*

object MongoSingleton {
    val database = setupMongoDatabase()
    private fun setupMongoDatabase(): MongoDatabase {
        val connectionString = System.getenv("MONGO_URI")
            ?: "mongodb+srv://hongsally192:122816DbMongo@cluster0.uxloaby.mongodb.net/?retryWrites=true&w=majority"
        val client = MongoClient.create(connectionString = connectionString)
        return client.getDatabase(databaseName = "notes_app")
    }
}
