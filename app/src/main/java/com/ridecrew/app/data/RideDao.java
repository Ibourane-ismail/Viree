/*
 * Projet       : Viree
 * Fichier      : RideDao.java
 * Description  : Requetes SQL des sorties et de leurs membres.
 * Responsable(s) :
 *   - Soulaimane Toufiq
 *   - Mohamed Reda Meskine
 *   - Ismail Ibourane
 *   - Mhamed Bentoumia
 */
package com.ridecrew.app.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;

import com.ridecrew.app.model.Member;
import com.ridecrew.app.model.Ride;

import java.util.List;

@Dao
public interface RideDao {
    @Transaction
    @Query("SELECT * FROM rides ORDER BY start_millis, id")
    List<RideWithMembers> all();

    @Transaction
    @Query("SELECT * FROM rides WHERE id = :id")
    RideWithMembers byId(int id);

    @Query("SELECT COUNT(*) FROM rides WHERE id = :id")
    int count(int id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Ride ride);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertMembers(List<Member> members);

    @Query("DELETE FROM rides WHERE id = :id")
    void delete(int id);

    @Query("UPDATE rides SET start_millis = :startMillis WHERE id = :id")
    void setStart(int id, long startMillis);

    @Query("UPDATE rides SET late_join_allowed = :allowed WHERE id = :id")
    void setLateJoin(int id, boolean allowed);

    @Query("UPDATE rides SET invitation = 0 WHERE id = :id")
    void clearInvitation(int id);

    @Query("UPDATE rides SET finished = 1 WHERE id = :id")
    void markFinished(int id);

    @Query("UPDATE members SET status = :status WHERE ride_id = :rideId AND me = 1")
    void setMyStatus(int rideId, String status);

    /** Apres une reprogrammation, tout le monde doit confirmer de nouveau. */
    @Query("UPDATE members SET status = 'accepted' WHERE ride_id = :rideId AND status IN ('confirmed', 'missed')")
    void resetConfirmations(int rideId);

    @Query("UPDATE members SET role = 'member' WHERE ride_id = :rideId AND role = 'sweeper'")
    void clearSweeper(int rideId);

    @Query("UPDATE members SET role = 'sweeper' WHERE id = :memberId")
    void makeSweeper(int memberId);
}
