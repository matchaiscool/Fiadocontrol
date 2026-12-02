export type Rol = 'ADMIN_SISTEMA' | 'ADMIN_TIENDA' | 'CLIENTE';

export interface UserProfile {
  idUsuario: number;
  username: string;
  email: string;
  rol: Rol;
  idTienda: number | null;
  nombreTienda: string | null;
  nombres: string | null;
  apellidos: string | null;
  telefono: string | null;
  estadoActivo: boolean;
}

export interface AuthResponse {
  token: string;
  usuario: UserProfile;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  username: string;
  email: string;
  password: string;
  nombres: string;
  apellidos: string;
  telefono?: string;
}
