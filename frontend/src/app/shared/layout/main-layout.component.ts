import { Component, computed, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { Rol } from '../../core/models/auth.model';

interface NavItem {
  label: string;
  route: string;
  icon: string;
  roles: Rol[];
}

@Component({
  selector: 'app-main-layout',
  standalone: true,
  imports: [CommonModule, RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <div class="shell">
      <aside class="sidebar">
        <div class="brand">
          <span class="brand-white">Fiado</span><span class="brand-blue">Control</span>
        </div>

        <nav class="nav-list">
          @for (item of visibleNav(); track item.route) {
            <a [routerLink]="item.route" routerLinkActive="active" class="nav-item">
              <span class="nav-icon">{{ item.icon }}</span>
              <span>{{ item.label }}</span>
            </a>
          }
        </nav>

        <div class="sidebar-footer">
          © 2026 FiadoControl
        </div>
      </aside>

      <div class="main-area">
        <header class="topbar">
          <div class="topbar-left">
            <div class="topbar-title">Sistema de control de fiados</div>
            <div class="topbar-subtitle">
              {{ user()?.nombreTienda || 'Gestión de clientes, créditos y pagos.' }}
            </div>
          </div>

          <div class="topbar-right">
            <div class="user-info">
              <div class="user-name">{{ fullName() }}</div>
              <div class="user-role">{{ roleLabel() }}</div>
            </div>
            <div class="avatar">{{ initials() }}</div>
            <button type="button" class="btn btn-outline btn-sm" (click)="logout()">
              Cerrar sesión
            </button>
          </div>
        </header>

        <main class="content">
          <router-outlet />
        </main>
      </div>
    </div>
  `,
  styles: [`
    .shell {
      display: flex;
      min-height: 100vh;
    }
    .sidebar {
      width: 225px;
      background-color: #0F172A;
      color: #CBD5E1;
      display: flex;
      flex-direction: column;
      flex-shrink: 0;
    }
    .brand {
      padding: 20px 22px;
      font-size: 20px;
      font-weight: 700;
      letter-spacing: -0.3px;
    }
    .brand-white { color: #FFFFFF; }
    .brand-blue { color: #3B82F6; }

    .nav-list {
      display: flex;
      flex-direction: column;
      gap: 4px;
      padding: 8px 12px;
      flex: 1;
    }
    .nav-item {
      display: flex;
      align-items: center;
      gap: 10px;
      padding: 10px 12px;
      border-radius: 8px;
      color: #CBD5E1;
      text-decoration: none;
      font-size: 13.5px;
      font-weight: 500;
      transition: background-color 0.15s ease, color 0.15s ease;

      &:hover {
        background-color: #1E293B;
        color: #FFFFFF;
      }
      &.active {
        background-color: #1E293B;
        color: #FFFFFF;
        font-weight: 600;
      }
    }
    .nav-icon {
      width: 18px;
      text-align: center;
      font-size: 14px;
    }
    .sidebar-footer {
      padding: 16px 20px;
      font-size: 11.5px;
      color: #64748B;
      border-top: 1px solid rgba(255, 255, 255, 0.06);
    }
    .main-area {
      flex: 1;
      display: flex;
      flex-direction: column;
      min-width: 0;
    }
    .topbar {
      background: #FFFFFF;
      border-bottom: 1px solid #E2E8F0;
      padding: 12px 28px;
      display: flex;
      justify-content: space-between;
      align-items: center;
      gap: 16px;
    }
    .topbar-title {
      font-size: 14px;
      font-weight: 600;
      color: #0F172A;
    }
    .topbar-subtitle {
      font-size: 12px;
      color: #64748B;
    }
    .topbar-right {
      display: flex;
      align-items: center;
      gap: 12px;
    }
    .user-info {
      text-align: right;
    }
    .user-name {
      font-size: 13.5px;
      font-weight: 600;
      color: #0F172A;
    }
    .user-role {
      font-size: 11.5px;
      color: #64748B;
    }
    .avatar {
      width: 36px;
      height: 36px;
      border-radius: 50%;
      background-color: #10B981;
      color: #FFFFFF;
      font-weight: 700;
      font-size: 14px;
      display: flex;
      align-items: center;
      justify-content: center;
      flex-shrink: 0;
    }
    .content {
      padding: 24px 28px;
      flex: 1;
    }
    @media (max-width: 768px) {
      .shell { flex-direction: column; }
      .sidebar { width: 100%; }
      .nav-list { flex-direction: row; overflow-x: auto; }
    }
  `]
})
export class MainLayoutComponent {
  private readonly auth = inject(AuthService);
  readonly user = this.auth.currentUser;

  private readonly navItems: NavItem[] = [
    { label: 'Comercios', route: '/tiendas', icon: '🏪', roles: ['ADMIN_SISTEMA'] },
    { label: 'Dashboard', route: '/dashboard', icon: '🏠', roles: ['ADMIN_TIENDA'] },
    { label: 'Catálogo', route: '/catalogo', icon: '📦', roles: ['ADMIN_TIENDA'] },
    { label: 'Clientes', route: '/clientes', icon: '👥', roles: ['ADMIN_TIENDA'] },
    { label: 'Créditos', route: '/fiados/nuevo', icon: '📄', roles: ['ADMIN_TIENDA'] },
    { label: 'Estados de cuenta', route: '/estados-cuenta', icon: '🧾', roles: ['ADMIN_TIENDA'] },
    { label: 'Pagos', route: '/pagos', icon: '💳', roles: ['ADMIN_TIENDA'] },
    { label: 'Usuarios', route: '/usuarios', icon: '👤', roles: ['ADMIN_SISTEMA', 'ADMIN_TIENDA'] },
    { label: 'Mi Cuenta', route: '/mi-cuenta', icon: '🏠', roles: ['CLIENTE'] },
    { label: 'Comprar', route: '/comprar', icon: '🛒', roles: ['CLIENTE'] },
    { label: 'Mis Compras', route: '/mis-compras', icon: '🛍️', roles: ['CLIENTE'] },
    { label: 'Mis Estados', route: '/mis-estados', icon: '🧾', roles: ['CLIENTE'] }
  ];

  readonly visibleNav = computed(() => {
    const rol = this.user()?.rol;
    if (!rol) return [];
    return this.navItems.filter((i) => i.roles.includes(rol));
  });

  readonly fullName = computed(() => {
    const u = this.user();
    if (!u) return '';
    const full = `${u.nombres ?? ''} ${u.apellidos ?? ''}`.trim();
    return full || u.username;
  });

  readonly initials = computed(() => {
    const name = this.fullName();
    return name ? name.charAt(0).toUpperCase() : 'U';
  });

  readonly roleLabel = computed(() => {
    const rol = this.user()?.rol;
    if (rol === 'ADMIN_SISTEMA') return 'Admin. Sistema';
    if (rol === 'ADMIN_TIENDA') return 'Administrador';
    return 'Cliente';
  });

  logout(): void {
    this.auth.logout();
  }
}
