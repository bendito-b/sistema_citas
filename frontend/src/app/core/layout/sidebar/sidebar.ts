import { Component, inject } from '@angular/core';
import { AuthService } from '../../services/auth';
import { Router, RouterLink } from '@angular/router';

@Component({
  selector: 'app-sidebar',
  imports: [RouterLink],
  templateUrl: './sidebar.html',
  styleUrl: './sidebar.css',
})
export class Sidebar {
  private authService = inject(AuthService);

  menuItems = [
    { label: 'Dashboard', path: '/dashboard', iconClass: 'fas fa-home' },
    { label: 'Citas Médicas', path: '/citas', iconClass: 'fas fa-calendar' },
    { label: 'Pacientes', path: '/pacientes', iconClass: 'fas fa-user-injured' },
  ];

  logout() {
    this.authService.logout();
  }
}
