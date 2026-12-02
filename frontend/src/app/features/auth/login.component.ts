import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { FieldHelpComponent } from '../../shared/field-help/field-help.component';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, FieldHelpComponent],
  template: `
    <div class="login-page">
      <div class="login-card">
        <div class="login-brand">FiadoControl</div>
        <div class="login-subtitle">
          {{ isRegisterMode() ? 'Crear cuenta de cliente' : 'Iniciar sesión' }}
        </div>

        @if (errorMsg()) {
          <div class="alert alert-error">{{ errorMsg() }}</div>
        }

        @if (!isRegisterMode()) {
          <form [formGroup]="loginForm" (ngSubmit)="onLogin()">
            <div class="form-group">
              <label for="email">Correo electrónico<app-field-help texto="Correo usado para iniciar sesión." /></label>
              <input id="email" type="email" formControlName="email" placeholder="ejemplo@correo.com" />
            </div>

            <div class="form-group" style="margin-top: 14px;">
              <label for="password">Contraseña<app-field-help texto="Clave de acceso de la cuenta." /></label>
              <input id="password" type="password" formControlName="password" placeholder="••••••••" />
            </div>

            <button type="submit" class="btn btn-primary full-btn" [disabled]="loading()">
              {{ loading() ? 'Ingresando...' : 'Ingresar' }}
            </button>
          </form>

          <div class="login-footer">
            ¿No tienes cuenta?
            <a href="javascript:void(0)" (click)="toggleMode()">Crear cuenta</a>
          </div>
        } @else {
          <form [formGroup]="registerForm" (ngSubmit)="onRegister()">
            <div class="form-grid" style="gap: 12px;">
              <div class="form-group">
                <label>Nombres<app-field-help texto="Nombres completos, como figuran en el DNI." /></label>
                <input type="text" formControlName="nombres" placeholder="Sus nombres" />
              </div>
              <div class="form-group">
                <label>Apellidos<app-field-help texto="Apellidos completos, como figuran en el DNI." /></label>
                <input type="text" formControlName="apellidos" placeholder="Sus apellidos" />
              </div>
            </div>

            <div class="form-group" style="margin-top: 12px;">
              <label>Usuario<app-field-help texto="Nombre de usuario único." /></label>
              <input type="text" formControlName="username" placeholder="usuario123" />
            </div>

            <div class="form-group" style="margin-top: 12px;">
              <label>Correo electrónico<app-field-help texto="Correo usado para iniciar sesión." /></label>
              <input type="email" formControlName="email" placeholder="ejemplo@correo.com" />
            </div>

            <div class="form-group" style="margin-top: 12px;">
              <label>Teléfono<app-field-help texto="Número de contacto, sin espacios ni guiones." /></label>
              <input type="text" formControlName="telefono" placeholder="999888777" />
            </div>

            <div class="form-group" style="margin-top: 12px;">
              <label>Contraseña<app-field-help texto="Clave de acceso de la cuenta." /></label>
              <input type="password" formControlName="password" placeholder="Mínimo 6 caracteres" />
            </div>

            <button type="submit" class="btn btn-primary full-btn" [disabled]="loading()">
              {{ loading() ? 'Registrando...' : 'Crear cuenta' }}
            </button>
          </form>

          <div class="login-footer">
            ¿Ya tienes cuenta?
            <a href="javascript:void(0)" (click)="toggleMode()">Iniciar sesión</a>
          </div>
        }
      </div>
    </div>
  `,
  styles: [`
    .login-page {
      min-height: 100vh;
      background-color: #EEF2F7;
      display: flex;
      align-items: center;
      justify-content: center;
      padding: 20px;
    }
    .login-card {
      width: 100%;
      max-width: 400px;
      background: #FFFFFF;
      border-radius: 12px;
      padding: 36px 32px;
      box-shadow: 0 10px 25px rgba(15, 23, 42, 0.07);
      border: 1px solid #E2E8F0;
    }
    .login-brand {
      text-align: center;
      font-size: 26px;
      font-weight: 700;
      color: #0F172A;
      margin-bottom: 4px;
    }
    .login-subtitle {
      text-align: center;
      font-size: 13.5px;
      color: #64748B;
      margin-bottom: 24px;
    }
    .full-btn {
      width: 100%;
      margin-top: 20px;
      padding: 11px;
      font-size: 14px;
    }
    .login-footer {
      text-align: center;
      margin-top: 18px;
      font-size: 13px;
      color: #64748B;

      a {
        color: #1D68F5;
        font-weight: 600;
        text-decoration: none;
        margin-left: 4px;
        &:hover { text-decoration: underline; }
      }
    }
  `]
})
export class LoginComponent {
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  readonly isRegisterMode = signal(false);
  readonly loading = signal(false);
  readonly errorMsg = signal('');

  readonly loginForm = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required]]
  });

  readonly registerForm = this.fb.nonNullable.group({
    nombres: ['', Validators.required],
    apellidos: ['', Validators.required],
    username: ['', [Validators.required, Validators.minLength(3)]],
    email: ['', [Validators.required, Validators.email]],
    telefono: [''],
    password: ['', [Validators.required, Validators.minLength(6)]]
  });

  toggleMode(): void {
    this.errorMsg.set('');
    this.isRegisterMode.update((v) => !v);
  }

  onLogin(): void {
    if (this.loginForm.invalid) {
      this.errorMsg.set('Ingrese un correo y contraseña válidos.');
      return;
    }
    this.loading.set(true);
    this.errorMsg.set('');
    this.auth.login(this.loginForm.getRawValue()).subscribe({
      next: () => {
        this.loading.set(false);
        this.router.navigate([this.auth.getDefaultRoute()]);
      },
      error: (err) => {
        this.loading.set(false);
        this.errorMsg.set(err?.error?.message || 'Error al iniciar sesión.');
      }
    });
  }

  onRegister(): void {
    if (this.registerForm.invalid) {
      this.errorMsg.set('Complete todos los campos obligatorios (contraseña mín. 6 caracteres).');
      return;
    }
    this.loading.set(true);
    this.errorMsg.set('');
    this.auth.register(this.registerForm.getRawValue()).subscribe({
      next: () => {
        this.loading.set(false);
        this.router.navigate([this.auth.getDefaultRoute()]);
      },
      error: (err) => {
        this.loading.set(false);
        this.errorMsg.set(err?.error?.message || 'Error al crear la cuenta.');
      }
    });
  }
}
