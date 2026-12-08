import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';

export interface Toast { id: number; tipo: 'success' | 'danger' | 'warning' | 'info'; mensagem: string; }

/** Toasts (Bootstrap alerts empilhados) + contador global de loading. */
@Injectable({ providedIn: 'root' })
export class UiService {
  private toastsSubject = new BehaviorSubject<Toast[]>([]);
  readonly toasts$ = this.toastsSubject.asObservable();
  private loadingSubject = new BehaviorSubject<boolean>(false);
  readonly loading$ = this.loadingSubject.asObservable();
  private pending = 0;
  private seq = 0;

  toast(mensagem: string, tipo: Toast['tipo'] = 'success'): void {
    const toast: Toast = { id: ++this.seq, tipo, mensagem };
    this.toastsSubject.next([...this.toastsSubject.value, toast]);
    setTimeout(() => this.dismiss(toast.id), 5000);
  }
  success(m: string): void { this.toast(m, 'success'); }
  error(m: string): void { this.toast(m, 'danger'); }
  warning(m: string): void { this.toast(m, 'warning'); }
  dismiss(id: number): void {
    this.toastsSubject.next(this.toastsSubject.value.filter(t => t.id !== id));
  }

  startLoading(): void { this.pending++; this.loadingSubject.next(true); }
  stopLoading(): void {
    this.pending = Math.max(0, this.pending - 1);
    this.loadingSubject.next(this.pending > 0);
  }
}
