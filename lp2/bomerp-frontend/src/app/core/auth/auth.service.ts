import { Injectable } from '@angular/core';
import { keycloak } from './keycloak';

@Injectable({
  providedIn: 'root',
})
export class AuthService {

  iniciarSesion(): Promise<void> {
    return keycloak.login();
  }

  cerrarSesion(): Promise<void> {
    return keycloak.logout({
      redirectUri: window.location.origin,
    });
  }

  estaAutenticado(): boolean {
    return keycloak.authenticated === true;
  }

  obtenerToken(): string | undefined {
    return keycloak.token;
  }

  async actualizarToken(): Promise<string | undefined> {
    if (!keycloak.authenticated) {
      return undefined;
    }

    await keycloak.updateToken(30);
    return keycloak.token;
  }
}
