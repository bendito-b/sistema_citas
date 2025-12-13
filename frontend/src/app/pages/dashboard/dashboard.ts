import { Component, inject } from '@angular/core';
import { AuthService } from '../../core/services/auth';
import { StatCard } from '../../shared/components/stat-card/stat-card';

@Component({
  selector: 'app-dashboard',
  imports: [StatCard],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css',
})
export class Dashboard {
  private authService = inject(AuthService);
  currentUser = this.authService.currentUser;

  get mainRole(): string {
    const roles = this.currentUser()?.authorities;
    if (!roles?.length) return 'Usuario';
    return roles[0].authority.replace('ROLE_', '');
  }
}
