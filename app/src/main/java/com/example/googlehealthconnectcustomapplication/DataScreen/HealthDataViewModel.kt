package com.example.googlehealthconnectcustomapplication.DataScreen

import android.content.Context
import android.content.Intent
import android.os.RemoteException
import android.widget.Toast
import androidx.core.net.toUri
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.HeartRateRecord
import androidx.health.connect.client.records.Record
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.records.metadata.Device
import androidx.health.connect.client.records.metadata.Metadata
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import kotlin.reflect.KClass
import kotlin.time.Duration

@HiltViewModel
class HealthDataViewModel @Inject constructor() : ViewModel() {
    private val _statusGoogleHealthConnect =
        MutableStateFlow<HealthPermissionsGrantedStatus>(HealthPermissionsGrantedStatus.Start)
    val statusGoogleHealthConnect: StateFlow<HealthPermissionsGrantedStatus> =
        _statusGoogleHealthConnect.asStateFlow()


    private var healthConnectClient: HealthConnectClient? = null

    val PERMISSIONS = setOf(
        HealthPermission.getReadPermission(HeartRateRecord::class),
        HealthPermission.getWritePermission(HeartRateRecord::class),
        HealthPermission.getReadPermission(StepsRecord::class),
        HealthPermission.getWritePermission(StepsRecord::class)
    )

    private fun checkAvailableGoogleHealthConnect(context: Context, providerPackageName: String) {
        val status = HealthConnectClient.getSdkStatus(context)
        if (status == HealthConnectClient.SDK_UNAVAILABLE) {
            Toast.makeText(
                context,
                "Google health connect has unavailable status",
                Toast.LENGTH_LONG
            ).show()
            _statusGoogleHealthConnect.value =
                HealthPermissionsGrantedStatus.UnavailableHealthConnect
            return
        }
        if (status == HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED) {
            val uriString =
                "market://details?id=$providerPackageName&url=healthconnect%3A%2F%2Fonboarding"
            context.startActivity(
                Intent(
                    Intent.ACTION_VIEW, uriString.toUri()
                )
                    .apply {
                        setPackage("com.android.vending")
                        putExtra("overlay", true)
                        putExtra("callerId", context.packageName)
                    }
            )
            _statusGoogleHealthConnect.value =
                HealthPermissionsGrantedStatus.UnavailableHealthConnect
            return
        }
        healthConnectClient = HealthConnectClient.getOrCreate(context, providerPackageName)
    }

    fun checkPermissionAndRun(context: Context, providerPackageName: String) {
        viewModelScope.launch {
            try {
                checkAvailableGoogleHealthConnect(context, providerPackageName)
                val permissionsGrantedStatus =
                    healthConnectClient?.permissionController?.getGrantedPermissions()
                if (permissionsGrantedStatus != null) {
                    if (permissionsGrantedStatus.containsAll(PERMISSIONS)) {
                        _statusGoogleHealthConnect.value = HealthPermissionsGrantedStatus.Granted
                    } else {
                        _statusGoogleHealthConnect.value = HealthPermissionsGrantedStatus.NotGranted
                    }
                } else {
                    _statusGoogleHealthConnect.value =
                        HealthPermissionsGrantedStatus.UnavailableHealthConnect
                }
            } catch (e: RemoteException) {
                _statusGoogleHealthConnect.value = HealthPermissionsGrantedStatus.Error(
                    e.message ?: "Ошибка подключения к сервису Google Health Connect"
                )
            } catch (e: Exception) {
                _statusGoogleHealthConnect.value =
                    HealthPermissionsGrantedStatus.Error(e.message ?: "Неизвестная ошибка")
            }
        }
    }

    fun updateStatus(status: HealthPermissionsGrantedStatus) {
        _statusGoogleHealthConnect.value = status
    }

    fun readHeartRateByTimeRange(
        startTime: Instant,
        endTime: Instant
    ): Flow<List<HealthItem.HeartRate>> = flow {
        while (currentCoroutineContext().isActive) {
            val response = healthConnectClient?.readRecords(
                ReadRecordsRequest(
                    HeartRateRecord::class,
                    timeRangeFilter = TimeRangeFilter.between(startTime, endTime)
                )
            )
            emit(response?.records?.map { it.toHeartRate() } ?: emptyList())
            delay(5000)
        }
    }

    fun readStepsByTimeRange(
        startTime: Instant,
        endTime: Instant
    ): Flow<List<HealthItem.Steps>> = flow {
        while (currentCoroutineContext().isActive) {
            val response = healthConnectClient?.readRecords(
                ReadRecordsRequest(
                    StepsRecord::class,
                    timeRangeFilter = TimeRangeFilter.between(startTime, endTime)
                )
            )
            emit(response?.records?.map { it.toSteps() } ?: emptyList())
            delay(5000)
        }
    }

    fun insertHeartRate(bpm: Long) {
        viewModelScope.launch {
            val now = Instant.now()
            try {
                val heartRateRecord = HeartRateRecord(
                    startTime = now,
                    endTime = now,
                    startZoneOffset = ZoneOffset.UTC,
                    endZoneOffset = ZoneOffset.UTC,
                    samples = listOf(
                        HeartRateRecord.Sample(
                            time = now,
                            beatsPerMinute = bpm
                        ),
                    ),
                    metadata = Metadata.autoRecorded(
                        device = Device(type = Device.TYPE_WATCH)
                    ),
                )
                healthConnectClient?.insertRecords(listOf(heartRateRecord))
            } catch (e: Exception) {
                _statusGoogleHealthConnect.value =
                    HealthPermissionsGrantedStatus.Error(e.message ?: "Неизвестная ошибка")
            }
        }
    }

    fun insertSteps(count: Long) {
        viewModelScope.launch {
            val endTime = Instant.now()
            val startTime = endTime.minus(1, ChronoUnit.HOURS)
            val now = Instant.now()
            try {
                val stepsRecord = StepsRecord(
                    count = count,
                    startTime = startTime,
                    endTime = endTime,
                    startZoneOffset = ZoneOffset.UTC,
                    endZoneOffset = ZoneOffset.UTC,
                    metadata = Metadata.autoRecorded(
                        device = Device(type = Device.TYPE_WATCH)
                    ),
                )
                healthConnectClient?.insertRecords(listOf(stepsRecord))
            } catch (e: Exception) {
                _statusGoogleHealthConnect.value =
                    HealthPermissionsGrantedStatus.Error(e.message ?: "Неизвестная ошибка")
            }
        }
    }

    fun readHeartRateAndSteps(startTime: Instant, endTime: Instant): Flow<List<HealthItem>> {
        val heartRate = readHeartRateByTimeRange(startTime, endTime)
        val steps = readStepsByTimeRange(startTime, endTime)
        val allFlow: Flow<List<HealthItem>> = combine(heartRate, steps) { heart, steps ->
            (heart + steps)
        }
        return allFlow
    }

    fun deleteHeartRateRecord(idList: List<String>) {
        deleteRecord(idList, HeartRateRecord::class)
    }

    fun deleteStepsRecord(idList: List<String>) {
        deleteRecord(idList, StepsRecord::class)
    }

    private fun deleteRecord(idList: List<String>, typeRecord: KClass<out Record>) {
        viewModelScope.launch {
            healthConnectClient?.deleteRecords(
                recordType = typeRecord,
                recordIdsList = idList,
                clientRecordIdsList = emptyList()
            )
        }
    }
}

sealed class HealthPermissionsGrantedStatus {
    data object Start : HealthPermissionsGrantedStatus()
    data object Granted : HealthPermissionsGrantedStatus()
    data object NotGranted : HealthPermissionsGrantedStatus()
    data object UnavailableHealthConnect : HealthPermissionsGrantedStatus()
    data class Error(val message: String) : HealthPermissionsGrantedStatus()
}

sealed class HealthItem {
    data class HeartRate(
        val id: String,
        val time: Instant,
        val bpm: Long
    ) : HealthItem()

    data class Steps(
        val id: String,
        val startTime: Instant,
        val endTime: Instant,
        val count: Long
    ) : HealthItem()
}

fun HeartRateRecord.toHeartRate(): HealthItem.HeartRate {
    val sample = this.samples.first()
    return HealthItem.HeartRate(
        id = this.metadata.id,
        time = sample.time,
        bpm = sample.beatsPerMinute
    )
}

fun StepsRecord.toSteps(): HealthItem.Steps {
    return HealthItem.Steps(
        id = this.metadata.id,
        startTime = this.startTime,
        endTime = this.endTime,
        count = count
    )
}
