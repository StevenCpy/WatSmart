package com.example

import com.mongodb.kotlin.client.coroutine.*

fun setupMongoDatabase(): MongoDatabase {
    val connectionString =
        "mongodb+srv://<username>:<password>@cluster0.uxloaby.mongodb.net/?retryWrites=true&w=majority"
    val client = MongoClient.create(connectionString = connectionString)
    return client.getDatabase(databaseName = "notes_app")
}
