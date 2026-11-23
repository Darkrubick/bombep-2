import { Component, inject } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialog, MatDialogModule } from '@angular/material/dialog';
import { Injectable } from '@angular/core';
import { firstValueFrom } from 'rxjs';

@Component({
  selector: 'app-confirmar-eliminacion',
  imports: [MatDialogModule],
  templateUrl: './confirmar-eliminacion.html',
  styleUrl: './confirmar-eliminacion.css',
})
export class ConfirmarEliminacionDialog {
  readonly datos: { nombre: string; tipo: string } = inject(MAT_DIALOG_DATA);
}

@Injectable({ providedIn: 'root' })
export class ConfirmarEliminacionService {
  private readonly dialog = inject(MatDialog);

  async confirmar(tipo: string, nombre: string): Promise<boolean> {
    const ref = this.dialog.open(ConfirmarEliminacionDialog, {
      data: { tipo, nombre },
      width: '440px',
      maxWidth: 'calc(100vw - 32px)',
      autoFocus: 'first-tabbable',
      ariaLabel: 'Confirmar eliminación',
    });
    return (await firstValueFrom(ref.afterClosed())) === true;
  }
}
