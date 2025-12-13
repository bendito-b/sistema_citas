import { Component, Input } from '@angular/core';
import { UserProfile } from '../../services/auth';

@Component({
  selector: 'app-header',
  imports: [],
  templateUrl: './header.html',
  styleUrl: './header.css',
})
export class Header {
  @Input() user: UserProfile | null = null;
  @Input() pageTitle: string = 'Panel Principal';

  private roleTitles: Record<string, string> = {
    ROLE_SUPER_ADMIN: 'Administrador Superior(a)',
    ROLE_ADMIN: 'Administrador(a)',
    ROLE_DOCTOR: 'Dr(a).',
    ROLE_NURSE: 'Lic. Enf.', // O lo que prefieras
    ROLE_USER: 'Sr(a).',
  };

  get userDisplayTitle(): string {
    if (!this.user || !this.user.authorities || this.user.authorities.length === 0) {
      return 'Usuario';
    }

    const roleCode = this.user.authorities[0].authority;

    return this.roleTitles[roleCode] || 'Usuario';
  }

  get userInitials(): string {
    if (!this.user) return 'U';
    // Usamos ?. por seguridad aunque el @if ya protege
    const first = this.user.names?.charAt(0) || '';
    const last = this.user.surnames?.charAt(0) || '';
    return (first + last).toUpperCase();
  }
}
