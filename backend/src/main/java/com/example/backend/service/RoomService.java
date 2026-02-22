package com.drawtogether.service;

import com.drawtogether.dto.Dto;
import com.drawtogether.entity.Room;
import com.drawtogether.entity.User;
import com.drawtogether.repository.RoomRepository;
import com.drawtogether.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class RoomService {

    private final RoomRepository roomRepo;
    private final UserRepository userRepo;

    public RoomService(RoomRepository roomRepo, UserRepository userRepo) {
        this.roomRepo = roomRepo;
        this.userRepo = userRepo;
    }

    public Dto.RoomResponse getOrCreate(String roomId, String userId) {
        Room room = roomRepo.findByRoomId(roomId).orElseGet(() -> {
            Room r = new Room();
            r.setRoomId(roomId);
            if (userId != null) {
                userRepo.findById(userId).ifPresent(r::setCreatedBy);
            }
            return roomRepo.save(r);
        });
        return new Dto.RoomResponse(room.getId(), room.getRoomId(), room.getCreatedAt().toString());
    }

    public Room getRoom(String roomId) {
        return roomRepo.findByRoomId(roomId)
            .orElseThrow(() -> new IllegalArgumentException("Room not found: " + roomId));
    }

    public Room getOrCreateEntity(String roomId, String userId) {
        return roomRepo.findByRoomId(roomId).orElseGet(() -> {
            Room r = new Room();
            r.setRoomId(roomId);
            if (userId != null) {
                userRepo.findById(userId).ifPresent(r::setCreatedBy);
            }
            return roomRepo.save(r);
        });
    }
}