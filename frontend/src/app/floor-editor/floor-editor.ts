import { CommonModule } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import {
  ConnectionType,
  Floor,
  FloorPlan,
  FloorPlanService,
  ObjectType,
  Room,
  RoomInput,
} from '../floor-plan.service';

interface RoomEditor extends RoomInput {
  id: number;
}

interface DragState {
  roomId: number;
  mode: 'move' | 'resize';
  pointerX: number;
  pointerY: number;
  room: Room;
}

@Component({
  selector: 'app-floor-editor',
  imports: [CommonModule, FormsModule],
  templateUrl: './floor-editor.html',
  styleUrl: './floor-editor.scss',
})
export class FloorEditor implements OnInit {
  readonly scale = 0.1;
  readonly floors = signal<Floor[]>([]);
  readonly plan = signal<FloorPlan | null>(null);
  readonly selectedRoomId = signal<number | null>(null);
  readonly editor = signal<RoomEditor | null>(null);
  readonly floorName = signal('');
  readonly roomName = signal('New room');
  readonly objectType = signal<ObjectType>('CHIMNEY');
  readonly connectionType = signal<ConnectionType>('DOOR');
  readonly fromRoomId = signal<number | null>(null);
  readonly toRoomId = signal<number | null>(null);
  readonly error = signal('');
  readonly selectedRoom = computed(() => this.plan()?.rooms.find((room) => room.id === this.selectedRoomId()) ?? null);

  private readonly floorPlan = inject(FloorPlanService);
  private drag: DragState | null = null;

  ngOnInit(): void {
    this.loadFloors();
  }

  loadFloors(): void {
    this.floorPlan.listFloors().subscribe({
      next: (floors) => {
        this.floors.set(floors);
        const activeId = this.plan()?.floor.id;
        const selected = floors.find((floor) => floor.id === activeId) ?? floors[0];
        if (selected) this.selectFloor(selected.id);
        else this.plan.set(null);
      },
      error: () => this.error.set('The floors could not be loaded.'),
    });
  }

  selectFloor(floorId: number): void {
    this.floorPlan.getPlan(floorId).subscribe({
      next: (plan) => {
        this.plan.set(plan);
        this.selectedRoomId.set(null);
        this.editor.set(null);
        this.fromRoomId.set(null);
        this.toRoomId.set(null);
        this.error.set('');
      },
      error: () => this.error.set('The selected floor could not be loaded.'),
    });
  }

  createFloor(): void {
    const name = this.floorName().trim();
    if (!name) return;
    this.floorPlan.createFloor(name).subscribe({
      next: (floor) => {
        this.floorName.set('');
        this.loadFloors();
        this.selectFloor(floor.id);
      },
      error: () => this.error.set('The floor could not be created.'),
    });
  }

  createRoom(): void {
    const floor = this.plan()?.floor;
    if (!floor) return;
    this.floorPlan.createRoom(floor.id, {
      name: this.roomName().trim() || 'New room', xMm: 0, yMm: 0, widthMm: 3000, depthMm: 2400, snapToGrid: true,
    }).subscribe({ next: () => this.refreshPlan(), error: () => this.error.set('The room could not be created.') });
  }

  selectRoom(room: Room): void {
    this.selectedRoomId.set(room.id);
    this.editor.set({
      id: room.id, name: room.name, xMm: room.xMm, yMm: room.yMm, widthMm: room.widthMm, depthMm: room.depthMm, snapToGrid: false,
    });
    this.fromRoomId.set(this.fromRoomId() ?? room.id);
  }

  updateEditor(field: keyof RoomInput, value: string | boolean): void {
    const editor = this.editor();
    if (!editor) return;
    this.editor.set({ ...editor, [field]: typeof value === 'boolean' ? value : field === 'name' ? value : Number(value) });
  }

  saveExactGeometry(): void {
    const editor = this.editor();
    if (!editor) return;
    this.floorPlan.updateRoom(editor.id, { ...editor, snapToGrid: false }).subscribe({
      next: () => this.refreshPlan(),
      error: () => this.error.set('Geometry must contain valid, positive dimensions.'),
    });
  }

  deleteSelectedRoom(): void {
    const room = this.selectedRoom();
    if (!room) return;
    this.floorPlan.deleteRoom(room.id).subscribe({ next: () => this.refreshPlan(), error: () => this.error.set('The room could not be deleted.') });
  }

  addObject(): void {
    const room = this.selectedRoom();
    if (!room) return;
    this.floorPlan.createObject(room.id, {
      type: this.objectType(), xMm: 200, yMm: 200, widthMm: 500, depthMm: 500, snapToGrid: true,
    }).subscribe({ next: () => this.refreshPlan(), error: () => this.error.set('The object could not be added.') });
  }

  addConnection(): void {
    const floor = this.plan()?.floor;
    const fromRoomId = this.fromRoomId();
    const toRoomId = this.toRoomId();
    if (!floor || fromRoomId === null || toRoomId === null) return;
    this.floorPlan.createConnection(floor.id, fromRoomId, toRoomId, this.connectionType()).subscribe({
      next: () => this.refreshPlan(),
      error: () => this.error.set('Select two different rooms on this floor.'),
    });
  }

  beginDrag(event: PointerEvent, room: Room, mode: 'move' | 'resize'): void {
    event.stopPropagation();
    this.selectRoom(room);
    this.drag = { roomId: room.id, mode, pointerX: event.clientX, pointerY: event.clientY, room };
    (event.currentTarget as SVGElement).setPointerCapture?.(event.pointerId);
  }

  dragRoom(event: PointerEvent): void {
    if (!this.drag) return;
    const deltaX = this.snap((event.clientX - this.drag.pointerX) / this.scale);
    const deltaY = this.snap((event.clientY - this.drag.pointerY) / this.scale);
    const original = this.drag.room;
    const changed: Room = this.drag.mode === 'move'
      ? { ...original, xMm: Math.max(0, original.xMm + deltaX), yMm: Math.max(0, original.yMm + deltaY) }
      : { ...original, widthMm: Math.max(50, original.widthMm + deltaX), depthMm: Math.max(50, original.depthMm + deltaY) };
    this.replaceRoom(changed);
  }

  finishDrag(): void {
    if (!this.drag) return;
    const room = this.plan()?.rooms.find((candidate) => candidate.id === this.drag?.roomId);
    this.drag = null;
    if (!room) return;
    this.floorPlan.updateRoom(room.id, this.toInput(room, true)).subscribe({
      next: () => this.refreshPlan(),
      error: () => this.error.set('The room change could not be saved.'),
    });
  }

  roomTransform(room: Room): string {
    return `translate(${room.xMm * this.scale} ${room.yMm * this.scale})`;
  }

  size(mm: number): number {
    return mm * this.scale;
  }

  centerX(roomId: number): number {
    const room = this.plan()?.rooms.find((candidate) => candidate.id === roomId);
    return room ? (room.xMm + room.widthMm / 2) * this.scale : 0;
  }

  centerY(roomId: number): number {
    const room = this.plan()?.rooms.find((candidate) => candidate.id === roomId);
    return room ? (room.yMm + room.depthMm / 2) * this.scale : 0;
  }

  formatArea(area: number): string {
    return `${area.toFixed(2)} m²`;
  }

  private refreshPlan(): void {
    const floor = this.plan()?.floor;
    if (floor) this.selectFloor(floor.id);
  }

  private replaceRoom(room: Room): void {
    const plan = this.plan();
    if (!plan) return;
    this.plan.set({ ...plan, rooms: plan.rooms.map((candidate) => candidate.id === room.id ? room : candidate) });
    this.editor.set({ ...this.toInput(room, false), id: room.id });
  }

  private toInput(room: Room, snapToGrid: boolean): RoomInput {
    return { name: room.name, xMm: room.xMm, yMm: room.yMm, widthMm: room.widthMm, depthMm: room.depthMm, snapToGrid };
  }

  private snap(value: number): number {
    return Math.round(value / 50) * 50;
  }
}
