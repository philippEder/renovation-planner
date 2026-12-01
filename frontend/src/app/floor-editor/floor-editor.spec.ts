import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { vi } from 'vitest';
import { FloorPlan, FloorPlanService } from '../floor-plan.service';
import { FloorEditor } from './floor-editor';

const plan: FloorPlan = {
  floor: { id: 1, name: 'EG', sortOrder: 0 },
  rooms: [
    { id: 10, name: 'Bad', xMm: 0, yMm: 0, widthMm: 3000, depthMm: 2400, grossAreaSqm: 7.2, usableAreaSqm: 6.1, objects: [{ id: 20, type: 'CHIMNEY', xMm: 0, yMm: 0, widthMm: 1000, depthMm: 1100, areaSqm: 1.1 }] },
    { id: 11, name: 'Diele', xMm: 3200, yMm: 0, widthMm: 1000, depthMm: 2400, grossAreaSqm: 2.4, usableAreaSqm: 2.4, objects: [] },
  ],
  connections: [{ id: 30, fromRoomId: 10, toRoomId: 11, type: 'DOOR' }],
  totals: { grossAreaSqm: 9.6, usableAreaSqm: 8.5 },
  overlapWarnings: [],
};

describe('FloorEditor', () => {
  const api = {
    listFloors: vi.fn(() => of([plan.floor])),
    getPlan: vi.fn(() => of(plan)),
    createFloor: vi.fn(),
    createRoom: vi.fn(),
    updateRoom: vi.fn(() => of(plan.rooms[0])),
    deleteRoom: vi.fn(),
    createObject: vi.fn(() => of(plan.rooms[0].objects[0])),
    createConnection: vi.fn(() => of(plan.connections[0])),
  };

  beforeEach(async () => {
    vi.clearAllMocks();
    await TestBed.configureTestingModule({
      imports: [FloorEditor],
      providers: [{ provide: FloorPlanService, useValue: api }],
    }).compileComponents();
  });

  it('renders rooms and their connection on the SVG canvas', () => {
    const fixture = TestBed.createComponent(FloorEditor);
    fixture.detectChanges();

    const canvas = fixture.nativeElement as HTMLElement;
    expect(canvas.querySelectorAll('g.room')).toHaveLength(2);
    expect(canvas.querySelector('line.connection')).not.toBeNull();
    expect(canvas.textContent).toContain('Bad');
  });

  it('saves numeric geometry without snapping', () => {
    const fixture = TestBed.createComponent(FloorEditor);
    fixture.detectChanges();
    const component = fixture.componentInstance;
    component.selectRoom(plan.rooms[0]);
    component.updateEditor('xMm', '125');
    component.saveExactGeometry();

    expect(api.updateRoom).toHaveBeenCalledWith(10, expect.objectContaining({ xMm: 125, snapToGrid: false }));
  });

  it('creates an object and a same-floor connection', () => {
    const fixture = TestBed.createComponent(FloorEditor);
    fixture.detectChanges();
    const component = fixture.componentInstance;
    component.selectRoom(plan.rooms[0]);
    component.addObject();
    component.fromRoomId.set(10);
    component.toRoomId.set(11);
    component.addConnection();

    expect(api.createObject).toHaveBeenCalledWith(10, expect.objectContaining({ type: 'CHIMNEY' }));
    expect(api.createConnection).toHaveBeenCalledWith(1, 10, 11, 'DOOR');
  });
});
