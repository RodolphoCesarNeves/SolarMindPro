package br.com.solarmind.pro.data.repository

import br.com.solarmind.pro.domain.model.SolarSnapshot
import kotlinx.coroutines.flow.Flow

interface SolarRepository {
    fun observeSnapshot(): Flow<SolarSnapshot?>
    suspend fun refresh(): Result<SolarSnapshot?>
}
