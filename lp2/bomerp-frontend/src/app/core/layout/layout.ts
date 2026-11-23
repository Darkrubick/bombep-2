import { Component, inject, signal } from '@angular/core';
import { RouterOutlet, RouterLink, RouterLinkActive } from '@angular/router';
import { MatToolbarModule } from '@angular/material/toolbar';
import { AuthService } from '../auth/auth.service';
import { keycloak } from '../auth/keycloak';

@Component({
  selector: 'app-layout',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, MatToolbarModule],
  templateUrl: './layout.html',
  styleUrl: './layout.css',
})
export class Layout {
  private readonly auth = inject(AuthService);
  readonly nombre = keycloak.tokenParsed?.['name'] || keycloak.tokenParsed?.['preferred_username'] || 'Usuario';
  readonly inicial = this.nombre.charAt(0).toUpperCase();
  readonly esAdmin = keycloak.hasRealmRole('ADMIN');
  readonly esDocente = keycloak.hasRealmRole('DOCENTE');
  readonly errorSesion = signal('');
  readonly cerrandoSesion = signal(false);

  async cerrarSesion(): Promise<void> {
    if (this.cerrandoSesion()) return;
    this.cerrandoSesion.set(true);
    this.errorSesion.set('');
    try {
      await this.auth.cerrarSesion();
    } catch {
      this.errorSesion.set('No se pudo cerrar la sesión. Inténtalo nuevamente.');
      this.cerrandoSesion.set(false);
    }
  }
}
