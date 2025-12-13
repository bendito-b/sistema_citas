import { Component, Input } from '@angular/core';
import { NgClass } from '@angular/common';

@Component({
  selector: 'app-stat-card',
  imports: [NgClass],
  templateUrl: './stat-card.html',
  styleUrl: './stat-card.css',
})
export class StatCard {
  @Input() title: string = '';
  @Input() value: string | number = 0;
  @Input() color: 'blue' | 'green' | 'purple' = 'blue';

  get borderColorClass() {
    const map = {
      blue: 'border-l-blue-500',
      green: 'border-l-green-500',
      purple: 'border-l-purple-500',
    };
    return map[this.color];
  }

  get iconBgClass() {
    const map = {
      blue: 'bg-blue-50 text-blue-500',
      green: 'bg-green-50 text-green-500',
      purple: 'bg-purple-50 text-purple-500',
    };
    return map[this.color];
  }
}
