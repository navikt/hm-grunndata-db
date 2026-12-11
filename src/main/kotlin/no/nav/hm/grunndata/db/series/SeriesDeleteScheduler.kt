package no.nav.hm.grunndata.db.series

import io.micronaut.scheduling.annotation.Scheduled
import jakarta.inject.Singleton
import kotlinx.coroutines.runBlocking
import no.nav.hm.micronaut.leaderelection.LeaderOnly

@Singleton
open class SeriesDeleteScheduler(private val seriesService: SeriesService) {

    @Scheduled(cron = "0 */5 * * * *")
    @LeaderOnly
    open fun deleteSeries() = runBlocking {
        seriesService.deleteSeries()
    }

}