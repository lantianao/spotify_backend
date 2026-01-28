package com.laioffer

import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.http.content.resource
import io.ktor.server.http.content.resources
import io.ktor.server.http.content.static
import io.ktor.server.http.content.staticBasePackage
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.Serializable

//Kotlin 对象 → JSON / 字符串 / ByteArray
//JSON / 字符串 → Kotlin 对象
@Serializable
data class Playlist(
    val id: Int,
    val songs: List<Song>
)
@Serializable
data class Song(
    val name: String,
    val lyric:String,
    val src: String,
    val length: String
)
fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    install(ContentNegotiation) {
        json(Json {
            prettyPrint = true
        })
    }
    // TODO: adding the routing configuration here
    routing {
        get("/") {
            call.respondText("Hello World!")
        }
        get("/hello") {
            call.respondText("Hello!")
        }
        get("/feed") {
            val jsonString:String? = this::class.java.classLoader.getResource("feed.json")?.readText()
            call.respondText(jsonString?:"")//?: 是fallback
        }
        get("/playlist") {
            val jsonString :String?= this::class.java.classLoader.getResource("playlists.json")?.readText()
            call.respondText(jsonString?:"")
        }
        get("/playlist/{id}") {
            //string->List, says decode/deserialize
            //List->serialize, says serialize
            this::class.java.classLoader.getResource("playlists.json")?.readText()?.let{ jsonString->
                val playlists : List<Playlist> = Json.decodeFromString(ListSerializer(Playlist.serializer()),jsonString)
                val id = call.parameters["id"]//id in get path
                val playlist: Playlist? = playlists.firstOrNull{ item->item.id.toString() == id}
                call.respondNullable(playlist)
            }?: call.respondText("null")

//            val playlists : List<Playlist> = Json.decodeFromString(ListSerializer(Playlist.serializer()),jsonString)
//            val id = call.parameters["id"]//id in get path
//            val playlist: Playlist? = playlists.firstOrNull{ item->item.id.toString() == id}
//            call.respondNullable(playlist)
        }

        static(remotePath = "/"){
            staticBasePackage = "static"
            static(remotePath = "songs"){
                resources("songs")
            }
        }
        myRouting {
            myGet("/") {

            }
        }

    }
}
fun myRouting(block: () -> Unit) {

}

fun myGet(path: String, block: () -> Unit) {

}
