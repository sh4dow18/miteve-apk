package app.miteve.data.mapper

import app.miteve.data.api.dto.ContentDto
import app.miteve.data.api.dto.ContinueWatchingDto
import app.miteve.data.api.dto.EpisodeDto
import org.junit.Assert.assertEquals
import org.junit.Test

class CatalogMapperTest {
    @Test
    fun `seasonFromEpisodeId extrae penultimo segmento`() {
        assertEquals(2, seasonFromEpisodeId("dune-2-7"))
        assertEquals(1, seasonFromEpisodeId("serie-con-guiones-1-12"))
    }

    @Test
    fun `seasonFromEpisodeId tolera formatos raros`() {
        assertEquals(0, seasonFromEpisodeId(""))
        assertEquals(0, seasonFromEpisodeId("sinepisodio"))
        assertEquals(0, seasonFromEpisodeId("a-b"))
        assertEquals(0, seasonFromEpisodeId("serie-x-y"))
    }

    @Test
    fun `continue watching mapea temporada del episodio`() {
        val dto = ContinueWatchingDto(
            id = 9,
            time = 120,
            content = ContentDto(id = "s1", title = "Serie"),
            episode = EpisodeDto(id = "s1-3-7", episodeNumber = 7, title = "E7"),
        )
        val entry = dto.toDomain()
        assertEquals(3, entry?.seasonNumber)
        assertEquals(7, entry?.episodeNumber)
        assertEquals("s1-3-7", entry?.episodeId)
    }

    @Test
    fun `continue watching pelicula queda sin temporada`() {
        val dto = ContinueWatchingDto(
            id = 10,
            time = 60,
            content = ContentDto(id = "m1", title = "Peli"),
            episode = null,
        )
        val entry = dto.toDomain()
        assertEquals(0, entry?.seasonNumber)
        assertEquals(null, entry?.episodeId)
    }

    @Test
    fun `content resuelve cover relativo a tmdb`() {
        val content = ContentDto(id = "m1", title = "Peli", cover = "/abc.jpg").toDomain()
        assertEquals("https://image.tmdb.org/t/p/w500/abc.jpg", content.cover)
        assertEquals("https://image.tmdb.org/t/p/w500/abc.jpg", content.displayArtwork)
    }

    @Test
    fun `content respeta url absoluta y vacios`() {
        val abs = ContentDto(id = "m2", title = "Peli", cover = "https://cdn.test/x.jpg").toDomain()
        assertEquals("https://cdn.test/x.jpg", abs.cover)
        val empty = ContentDto(id = "m3", title = "Peli").toDomain()
        assertEquals("", empty.cover)
        assertEquals("", empty.displayArtwork)
    }

    @Test
    fun `episode resuelve cover relativo a tmdb`() {
        val ep = EpisodeDto(id = "s1-1-2", episodeNumber = 2, title = "E2", cover = "/ep.jpg").toDomain()
        assertEquals("https://image.tmdb.org/t/p/w500/ep.jpg", ep.cover)
    }
}
