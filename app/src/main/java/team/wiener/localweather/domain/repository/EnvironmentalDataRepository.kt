package team.wiener.localweather.domain.repository

import kotlinx.coroutines.flow.Flow
import team.wiener.localweather.domain.model.EnvironmentalData

interface EnvironmentalDataRepository {
    fun getEnvironmentalData(): Flow<EnvironmentalData>
}
