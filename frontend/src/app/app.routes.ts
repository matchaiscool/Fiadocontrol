import { Routes } from '@angular/router';
import { authGuard, roleGuard } from './core/guards/auth.guard';
import { MainLayoutComponent } from './shared/layout/main-layout.component';
import { LoginComponent } from './features/auth/login.component';
import { TiendasComponent } from './features/admin/tiendas.component';
import { UsuariosComponent } from './features/admin/usuarios.component';
import { DashboardComponent } from './features/dashboard/dashboard.component';
import { CatalogoComponent } from './features/catalogo/catalogo.component';
import { ClientesListComponent } from './features/clientes/clientes-list.component';
import { ClienteFormComponent } from './features/clientes/cliente-form.component';
import { RegistrarFiadoComponent } from './features/fiados/registrar-fiado.component';
import { CronogramaPagosComponent } from './features/fiados/cronograma-pagos.component';
import { EstadosCuentaComponent } from './features/cobranza/estados-cuenta.component';
import { PagosCobranzaComponent } from './features/cobranza/pagos-cobranza.component';
import { MiCuentaResumenComponent } from './features/portal/mi-cuenta-resumen.component';
import { ComprarComponent } from './features/portal/comprar.component';
import { MisComprasComponent } from './features/portal/mis-compras.component';
import { MisEstadosCuentaComponent } from './features/portal/mis-estados-cuenta.component';

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  {
    path: '',
    component: MainLayoutComponent,
    canActivate: [authGuard],
    children: [
      { path: 'tiendas', component: TiendasComponent, canActivate: [roleGuard(['ADMIN_SISTEMA'])] },
      { path: 'usuarios', component: UsuariosComponent, canActivate: [roleGuard(['ADMIN_SISTEMA', 'ADMIN_TIENDA'])] },
      { path: 'dashboard', component: DashboardComponent, canActivate: [roleGuard(['ADMIN_TIENDA'])] },
      { path: 'catalogo', component: CatalogoComponent, canActivate: [roleGuard(['ADMIN_TIENDA'])] },
      { path: 'clientes', component: ClientesListComponent, canActivate: [roleGuard(['ADMIN_TIENDA'])] },
      { path: 'clientes/nuevo', component: ClienteFormComponent, canActivate: [roleGuard(['ADMIN_TIENDA'])] },
      { path: 'clientes/:id/editar', component: ClienteFormComponent, canActivate: [roleGuard(['ADMIN_TIENDA'])] },
      { path: 'fiados/nuevo', component: RegistrarFiadoComponent, canActivate: [roleGuard(['ADMIN_TIENDA'])] },
      { path: 'fiados/lista', component: CronogramaPagosComponent, canActivate: [roleGuard(['ADMIN_TIENDA'])] },
      { path: 'fiados/:id/cronograma', component: CronogramaPagosComponent, canActivate: [roleGuard(['ADMIN_TIENDA'])] },
      { path: 'estados-cuenta', component: EstadosCuentaComponent, canActivate: [roleGuard(['ADMIN_TIENDA'])] },
      { path: 'pagos', component: PagosCobranzaComponent, canActivate: [roleGuard(['ADMIN_TIENDA'])] },
      { path: 'mi-cuenta', component: MiCuentaResumenComponent, canActivate: [roleGuard(['CLIENTE'])] },
      { path: 'comprar', component: ComprarComponent, canActivate: [roleGuard(['CLIENTE'])] },
      { path: 'mis-compras', component: MisComprasComponent, canActivate: [roleGuard(['CLIENTE'])] },
      { path: 'mis-estados', component: MisEstadosCuentaComponent, canActivate: [roleGuard(['CLIENTE'])] },
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' }
    ]
  },
  { path: '**', redirectTo: 'login' }
];
