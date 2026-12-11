package no.nav.hm.grunndata.db.internal

import io.micronaut.http.annotation.Controller
import io.micronaut.http.annotation.Put
import no.nav.hm.grunndata.db.iso.IsoMapService
import no.nav.hm.grunndata.db.product.ProductRepository
import no.nav.hm.grunndata.db.series.SeriesRepository

@Controller("/internal")
class SeriesIso22UpdateController(private val seriesRepository: SeriesRepository,
                                  private val productRepository: ProductRepository,
                                  private val isoMapService: IsoMapService) {

    @Put("/db/mapIso22")
    suspend fun mapIso22() {
        mapIsoCode16ToIsoCode22()
    }

    suspend fun mapIsoCode16ToIsoCode22() {
        val series = seriesRepository.findAll()
        series.collect { serie ->
            if (serie.isoCategory.isNotBlank()) {
                isoMapService.mapIso16To22(serie.isoCategory)?.let { isoMap ->
                    if (isoMap.verified && isoMap.code22.isNotBlank() && serie.isoCategory22 == isoMap.code22) {
                        LOG.info("Mapping found already for isoCategory {} to isoCategory22 {}", serie.isoCategory, serie.isoCategory22)
                    } else if (isoMap.verified && isoMap.code22.isNotBlank()
                        && getLevelFromIsoCode(serie.isoCategory) == getLevelFromIsoCode(isoMap.code22)) {
                            seriesRepository.update(serie.copy(isoCategory22 = isoMap.code22))
                            productRepository.findBySeriesUUID(serie.id).forEach {
                                productRepository.update(it.copy(isoCategory22 = isoMap.code22))
                        }
                    }
                    else {
                        LOG.warn("Mapping for ${serie.isoCategory} is not verified or code22 is blank or level does not match")
                    }
                } ?: run {
                    LOG.warn("Could not find mapping for ${serie.isoCategory}")
                }
            }
        }
        LOG.info("Finished mapping isoCategory to isoCategory22 for all series")
    }

    fun getLevelFromIsoCode(isoCode: String): Int {
        return when (isoCode.length) {
            2 -> 1
            4 -> 2
            6 -> 3
            8 -> 4
            else -> 0
        }
    }

    companion object {
        private val LOG = org.slf4j.LoggerFactory.getLogger(SeriesIso22UpdateController::class.java)
    }
}