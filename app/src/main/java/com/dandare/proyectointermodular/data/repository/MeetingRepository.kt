package com.dandare.proyectointermodular.data.repository

import com.dandare.proyectointermodular.data.dao.MeetingDao
import com.dandare.proyectointermodular.data.model.Meeting
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MeetingRepository @Inject constructor(
    private val meetingDao: MeetingDao
) {
    fun getAllMeetings(): Flow<List<Meeting>> = meetingDao.getAllMeetings()

    suspend fun getMeetingById(id: Int): Meeting? = meetingDao.getMeetingById(id)

    suspend fun insertMeeting(meeting: Meeting) = meetingDao.insertMeeting(meeting)

    suspend fun updateMeeting(meeting: Meeting) = meetingDao.updateMeeting(meeting)

    suspend fun deleteMeeting(meeting: Meeting) = meetingDao.deleteMeeting(meeting)

    suspend fun deleteMeetingById(id: Int) = meetingDao.deleteMeetingById(id)
}
