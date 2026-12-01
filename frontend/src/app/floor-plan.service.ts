import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

export type ObjectType = 'CHIMNEY' | 'WALL' | 'COLUMN' | 'SHAFT' | 'STAIRS';
export type ConnectionType = 'DOOR' | 'PASSAGE' | 'OPENING';

export interface Floor {
  id: number;
  name: string;
  sortOrder: number;
}

export interface RoomObject {
  id: number;
  type: ObjectType;
  xMm: number;
  yMm: number;
  widthMm: number;
  depthMm: number;
  areaSqm: number;
}

export interface Room {
  id: number;
  name: string;
  xMm: number;
  yMm: number;
  widthMm: number;
  depthMm: number;
  grossAreaSqm: number;
  usableAreaSqm: number;
  objects: RoomObject[];
}

export interface RoomConnection {
  id: number;
  fromRoomId: number;
  toRoomId: number;
  type: ConnectionType;
}

export interface OverlapWarning {
  firstRoomId: number;
  firstRoomName: string;
  secondRoomId: number;
  secondRoomName: string;
}

export interface FloorPlan {
  floor: Floor;
  rooms: Room[];
  connections: RoomConnection[];
  totals: { grossAreaSqm: number; usableAreaSqm: number };
  overlapWarnings: OverlapWarning[];
}

export interface RoomInput {
  name: string;
  xMm: number;
  yMm: number;
  widthMm: number;
  depthMm: number;
  snapToGrid: boolean;
}

export interface ObjectInput {
  type: ObjectType;
  xMm: number;
  yMm: number;
  widthMm: number;
  depthMm: number;
  snapToGrid: boolean;
}

@Injectable({ providedIn: 'root' })
export class FloorPlanService {
  private readonly http = inject(HttpClient);

  listFloors(): Observable<Floor[]> {
    return this.http.get<Floor[]>('/api/floors');
  }

  createFloor(name: string): Observable<Floor> {
    return this.http.post<Floor>('/api/floors', { name });
  }

  renameFloor(id: number, name: string): Observable<Floor> {
    return this.http.put<Floor>(`/api/floors/${id}`, { name });
  }

  deleteFloor(id: number): Observable<void> {
    return this.http.delete<void>(`/api/floors/${id}`);
  }

  getPlan(floorId: number): Observable<FloorPlan> {
    return this.http.get<FloorPlan>(`/api/floors/${floorId}/plan`);
  }

  createRoom(floorId: number, input: RoomInput): Observable<Room> {
    return this.http.post<Room>(`/api/floors/${floorId}/rooms`, input);
  }

  updateRoom(roomId: number, input: RoomInput): Observable<Room> {
    return this.http.put<Room>(`/api/rooms/${roomId}`, input);
  }

  deleteRoom(roomId: number): Observable<void> {
    return this.http.delete<void>(`/api/rooms/${roomId}`);
  }

  createObject(roomId: number, input: ObjectInput): Observable<RoomObject> {
    return this.http.post<RoomObject>(`/api/rooms/${roomId}/objects`, input);
  }

  createConnection(floorId: number, fromRoomId: number, toRoomId: number, type: ConnectionType): Observable<RoomConnection> {
    return this.http.post<RoomConnection>(`/api/floors/${floorId}/connections`, { fromRoomId, toRoomId, type });
  }
}
