import { TestBed } from '@angular/core/testing';
import { FieldHelpComponent } from './field-help.component';

describe('FieldHelpComponent', () => {
  it('muestra el texto y lo expone a lectores de pantalla', async () => {
    const f = TestBed.createComponent(FieldHelpComponent);
    f.componentRef.setInput('texto', 'Ayuda de prueba');
    await f.whenStable();
    const el: HTMLElement = f.nativeElement;
    expect(el.querySelector('.globo')?.textContent).toBe('Ayuda de prueba');
    expect(el.querySelector('.icono')?.getAttribute('aria-label')).toBe('Ayuda de prueba');
  });
});
