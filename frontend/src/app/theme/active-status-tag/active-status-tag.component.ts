import { Component, OnInit, Input } from '@angular/core';

@Component({
  selector: 'app-active-status-tag',
  templateUrl: './active-status-tag.component.html',
})
export class ActiveStatusTagComponent implements OnInit {

  @Input() active: boolean;

  constructor() { }

  ngOnInit(): void { }

}
