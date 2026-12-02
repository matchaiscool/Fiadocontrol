import { Component, input } from '@angular/core';

/** Icono "?" que muestra un texto de ayuda al pasar el mouse, tocarlo o enfocarlo con el teclado. */
@Component({
  selector: 'app-field-help',
  standalone: true,
  template: `<span class="icono" tabindex="0" role="note" [attr.aria-label]="texto()">?<span class="globo" aria-hidden="true">{{ texto() }}</span></span>`,
  styles: [`
    .icono { position: relative; display: inline-flex; align-items: center; justify-content: center; width: 16px; height: 16px;
      margin-left: 6px; border-radius: 50%; background: #2563eb; color: #fff; font-size: 11px; font-weight: 700; cursor: help; }
    .globo { display: none; position: absolute; z-index: 50; top: 22px; left: -60px; width: 220px; padding: 8px 10px; border-radius: 6px;
      background: #0f172a; color: #fff; font-size: 12px; font-weight: 400; line-height: 1.4; text-align: left; white-space: normal; text-transform: none; }
    .icono:hover .globo, .icono:focus .globo { display: block; }
  `],
})
export class FieldHelpComponent {
  readonly texto = input.required<string>();
}
