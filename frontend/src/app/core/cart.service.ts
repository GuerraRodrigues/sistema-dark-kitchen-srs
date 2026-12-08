import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable, map } from 'rxjs';
import { CartItem } from './models';

const CART_KEY = 'dk_carrinho';

/** Carrinho persistido em localStorage. */
@Injectable({ providedIn: 'root' })
export class CartService {
  private itemsSubject = new BehaviorSubject<CartItem[]>(this.read());
  readonly items$: Observable<CartItem[]> = this.itemsSubject.asObservable();
  readonly count$: Observable<number> = this.items$.pipe(
    map(items => items.reduce((s, i) => s + i.quantidade, 0)));
  readonly subtotal$: Observable<number> = this.items$.pipe(map(() => this.subtotal));

  get items(): CartItem[] { return this.itemsSubject.value; }
  get subtotal(): number {
    return this.items.reduce((s, i) => s + i.preco * i.quantidade, 0);
  }
  get count(): number { return this.items.reduce((s, i) => s + i.quantidade, 0); }

  add(item: Omit<CartItem, 'quantidade'>, quantidade = 1): void {
    const items = [...this.items];
    const idx = items.findIndex(i =>
      i.pratoId === item.pratoId && (i.observacoes ?? '') === (item.observacoes ?? ''));
    if (idx >= 0) items[idx] = { ...items[idx], quantidade: items[idx].quantidade + quantidade };
    else items.push({ ...item, quantidade });
    this.persist(items);
  }

  setQuantity(index: number, quantidade: number): void {
    const items = [...this.items];
    if (!items[index]) return;
    if (quantidade <= 0) items.splice(index, 1);
    else items[index] = { ...items[index], quantidade };
    this.persist(items);
  }

  setObservacoes(index: number, observacoes: string): void {
    const items = [...this.items];
    if (!items[index]) return;
    items[index] = { ...items[index], observacoes };
    this.persist(items);
  }

  remove(index: number): void {
    const items = [...this.items];
    items.splice(index, 1);
    this.persist(items);
  }

  clear(): void { this.persist([]); }

  private persist(items: CartItem[]): void {
    try { localStorage.setItem(CART_KEY, JSON.stringify(items)); } catch { /* noop */ }
    this.itemsSubject.next(items);
  }

  private read(): CartItem[] {
    try {
      const raw = localStorage.getItem(CART_KEY);
      const parsed = raw ? JSON.parse(raw) : [];
      return Array.isArray(parsed) ? parsed.filter(i => i && i.pratoId != null) : [];
    } catch { return []; }
  }
}
