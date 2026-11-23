import { provideAppInitializer, inject } from '@angular/core';
import { keycloak } from './keycloak';

export function provideKeycloakInitializer() {
  return provideAppInitializer(async () => {
    await keycloak.init({
      onLoad: 'login-required',
      pkceMethod: 'S256',
      checkLoginIframe: false,
    });
  });
}
