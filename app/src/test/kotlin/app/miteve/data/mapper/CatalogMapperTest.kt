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
}
