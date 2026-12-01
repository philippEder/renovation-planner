import { Component } from '@angular/core';
import { FloorEditor } from '../floor-editor/floor-editor';

@Component({
  selector: 'app-home',
  imports: [FloorEditor],
  template: `<app-floor-editor />`,
})
export class Home {}
