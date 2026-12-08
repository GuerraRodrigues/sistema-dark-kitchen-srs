import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { ApiService } from '../core/api.service';
import { CartService } from '../core/cart.service';
import { UiService } from '../core/ui.service';
import { errorMessage, orderId, pick } from '../core/models';

/**
 * Checkout (rota protegida: sem login, o guard manda ao /login com
 * returnUrl=/checkout). Pagamento simulado: nenhum gateway e chamado,
 * o pedido e criado como pago no ato (campo formaPagamento informativo).
 */
@Component({
  selector: 'app-checkout',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
    <section class="py-4">
      <h1 class="fw-bold mb-3">Finalizar pedido</h1>
      <div *ngIf="!cart.items.length" class="alert alert-info">
        Seu carrinho esta vazio. <a routerLink="/cardapio">Ver cardapio</a></div>
      <form [formGroup]="form" (ngSubmit)="confirmar()" *ngIf="cart.items.length" novalidate>
        <div class="row g-3">
          <div class="col-12 col-lg-7">
            <div class="card shadow-sm mb-3"><div class="card-body">
              <h2 class="h5">Endereco de entrega</h2>
              <div class="row g-2">
                <div class="col-12 col-md-8">
                  <label class="form-label" for="logradouro">Rua / logradouro *</label>
                  <input id="logradouro" class="form-control" formControlName="logradouro"
                         [class.is-invalid]="invalido('logradouro')">
                </div>
                <div class="col-6 col-md-4">
                  <label class="form-label" for="numero">Numero *</label>
                  <input id="numero" class="form-control" formControlName="numero"
                         [class.is-invalid]="invalido('numero')">
                </div>
                <div class="col-12 col-md-6">
                  <label class="form-label" for="complemento">Complemento</label>
                  <input id="complemento" class="form-control" formControlName="complemento">
                </div>
                <div class="col-12 col-md-6">
                  <label class="form-label" for="bairro">Bairro *</label>
                  <input id="bairro" class="form-control" formControlName="bairro"
                         [class.is-invalid]="invalido('bairro')">
                </div>
                <div class="col-12 col-md-6">
                  <label class="form-label" for="cidade">Cidade *</label>
                  <input id="cidade" class="form-control" formControlName="cidade"
                         [class.is-invalid]="invalido('cidade')">
                </div>
                <div class="col-12 col-md-6">
                  <label class="form-label" for="cep">CEP</label>
                  <input id="cep" class="form-control" formControlName="cep" inputmode="numeric"
                         placeholder="00000-000">
                </div>
              </div>
              <div class="mt-3">
                <label class="form-label" for="observacoes">Observacoes do pedido</label>
                <textarea id="observacoes" class="form-control" rows="2" formControlName="observacoes"></textarea>
              </div>
            </div></div>
            <div class="card shadow-sm"><div class="card-body">
              <h2 class="h5">Pagamento <span class="badge text-bg-warning">simulado</span></h2>
              <div class="form-check" *ngFor="let op of pagamentos">
                <input class="form-check-input" type="radio" [id]="'pg-' + op.valor"
                       formControlName="formaPagamento" [value]="op.valor">
                <label class="form-check-label" [for]="'pg-' + op.valor">{{ op.rotulo }}</label>
              </div>
              <p class="text-muted small mb-0 mt-2">
                Ambiente de demonstracao: nenhum valor e cobrado; o pedido e registrado como pago.</p>
            </div></div>
          </div>
          <div class="col-12 col-lg-5">
            <div class="card shadow-sm"><div class="card-body">
              <h2 class="h5">Itens</h2>
              <div class="d-flex justify-content-between small py-1 border-bottom"
                   *ngFor="let item of cart.items">
                <span>{{ item.quantidade }}x {{ item.nome }}
                  <span class="text-muted" *ngIf="item.observacoes">({{ item.observacoes }})</span></span>
                <span>{{ item.preco * item.quantidade | currency:'BRL' }}</span>
              </div>
              <div class="d-flex justify-content-between fw-bold fs-5 mt-3">
                <span>Total</span><span>{{ cart.subtotal | currency:'BRL' }}</span></div>
              <div class="alert alert-danger mt-3" *ngIf="erro">{{ erro }}</div>
              <button class="btn btn-accent w-100 mt-3" [disabled]="enviando">
                {{ enviando ? 'Enviando...' : 'Confirmar e pagar (simulado)' }}</button>
              <a class="btn btn-outline-secondary w-100 mt-2" routerLink="/carrinho">Voltar ao carrinho</a>
            </div></div>
          </div>
        </div>
      </form>
    </section>`
})
export class CheckoutComponent implements OnInit {
  enviando = false; erro = '';
  pagamentos = [
    { valor: 'PIX', rotulo: 'Pix (simulado)' },
    { valor: 'CARTAO_CREDITO', rotulo: 'Cartao de credito (simulado)' },
    { valor: 'DINHEIRO', rotulo: 'Dinheiro na entrega' }
  ];
  form = this.fb.group({
    logradouro: ['', Validators.required], numero: ['', Validators.required],
    complemento: [''], bairro: ['', Validators.required], cidade: ['', Validators.required],
    cep: [''], observacoes: [''], formaPagamento: ['PIX', Validators.required]
  });
  constructor(private fb: FormBuilder, public cart: CartService, private api: ApiService,
              private router: Router, private ui: UiService) {}
  ngOnInit(): void { /* guard garante login; carrinho vazio tratado no template */ }
  invalido(campo: string): boolean {
    const c = this.form.get(campo);
    return !!c && c.invalid && (c.touched || c.dirty);
  }
  confirmar(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    if (!this.cart.items.length) return;
    const v = this.form.getRawValue();
    const enderecoEntrega = [v.logradouro, v.numero, v.complemento, v.bairro, v.cidade, v.cep]
      .map(s => (s ?? '').trim()).filter(Boolean).join(', ');
    const body = {
      enderecoEntrega,
      observacoes: v.observacoes?.trim() || undefined,
      canal: 'SITE',
      formaPagamento: v.formaPagamento,
      pago: true,
      itens: this.cart.items.map(i => ({
        pratoId: i.pratoId, quantidade: i.quantidade,
        observacoes: i.observacoes?.trim() || undefined
      }))
    };
    this.enviando = true; this.erro = '';
    this.api.criarPedido(body).subscribe({
      next: pedido => {
        this.enviando = false;
        this.cart.clear();
        this.ui.success('Pedido criado e pago (simulado).');
        const id = orderId(pedido) ?? pick(pedido, 'pedido.id');
        this.router.navigate(id ? ['/pedido', id] : ['/meus-pedidos']);
      },
      error: e => { this.enviando = false; this.erro = errorMessage(e, 'Nao foi possivel criar o pedido.'); }
    });
  }
}
