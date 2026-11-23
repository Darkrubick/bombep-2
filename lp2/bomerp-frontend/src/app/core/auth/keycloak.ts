import Keycloak from 'keycloak-js';

export const keycloak = new Keycloak({
  url: location.protocol === 'https:' ? `${location.origin}/auth` : 'http://localhost:38080',
  realm: 'bomerp',
  clientId: 'bomerp-frontend',
});
