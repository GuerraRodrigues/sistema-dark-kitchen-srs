import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthService } from '../core/auth.service';
import { UiService } from '../core/ui.service';
import { errorMessage } from '../core/models';

/** Login e cadastro (mode via route.data). Apos autenticar volta para
 *  ?returnUrl= (ex.: /checkout) ou para a area do perfil. */
@Component({
  selector: 'app-auth',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
    <section class="py-5"><div class="row justify-content-center"><div class="col-12 col-sm-8 col-md-6 col-lg-4">
      <div class="card shadow-sm"><div class="card-body p-4">
        <h1 class="h4 fw-bold text-center mb-3">{{ cadastro ? 'Criar conta' : 'Entrar' }}</h1>
        <form [formGroup]="form" (ngSubmit)="enviar()" novalidate>
          <div class="mb-3" *ngIf="cadastro">
            <label class="form-label" for="nome">Nome</label>
            <input id="nome" class="form-control" formControlName="nome" autocomplete="name"
                   [class.is-invalid]="invalido('nome')">
            <div class="invalid-feedback">Informe seu nome.</div>
          </div>
          <div class="mb-3">
            <label class="form-label" for="email">E-mail</label>
            <input id="email" type="email" class="form-control" formControlName="email" autocomplete="email"
                   [class.is-invalid]="invalido('email')">
            <div class="invalid-feedback">Informe um e-mail valido.</div>
          </div>
          <div class="mb-3">
            <label class="form-label" for="senha">Senha</label>
            <input id="senha" type="password" class="form-control" formControlName="senha"
                   [attr.autocomplete]="cadastro ? 'new-password' : 'current-password'"
                   [class.is-invalid]="invalido('senha')">
            <div class="invalid-feedback">A senha deve ter ao menos 6 caracteres.</div>
          </div>
          <div class="alert alert-danger" *ngIf="erro">{{ erro }}</div>
          <button class="btn btn-accent w-100" [disabled]="enviando">
            {{ enviando ? 'Aguarde...' : (cadastro ? 'Cadastrar' : 'Entrar') }}</button>
        </form>
        <p class="text-center mt-3 mb-0 small">
          <ng-container *ngIf="!cadastro">Ainda nao tem conta?
            <a routerLink="/cadastro" [queryParams]="query">Cadastre-se</a></ng-container>
          <ng-container *ngIf="cadastro">Ja tem conta?
            <a routerLink="/login" [queryParams]="query">Entre</a></ng-container>
        </p>
      </div></div>
    </div></div></section>`
})
export class AuthComponent implements OnInit {
  cadastro = false; enviando = false; erro = '';
  query: Record<string, string> = {};
  form = this.fb.group({
    nome: [''],
    email: ['', [Validators.required, Validators.email]],
    senha: ['', [Validators.required, Validators.minLength(6)]]
  });
  constructor(private fb: FormBuilder, private route: ActivatedRoute, private router: Router,
              private auth: AuthService, private ui: UiService) {}
  ngOnInit(): void {
    this.cadastro = this.route.snapshot.data['mode'] === 'cadastro';
    const returnUrl = this.route.snapshot.queryParamMap.get('returnUrl');
    if (returnUrl) this.query = { returnUrl };
    if (this.cadastro) this.form.controls.nome.addValidators(Validators.required);
  }
  invalido(campo: string): boolean {
    const c = this.form.get(campo);
    return !!c && c.invalid && (c.touched || c.dirty);
  }
  enviar(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.enviando = true; this.erro = '';
    const { nome, email, senha } = this.form.getRawValue();
    const req$ = this.cadastro
      ? this.auth.register(nome ?? '', email ?? '', senha ?? '')
      : this.auth.login(email ?? '', senha ?? '');
    req$.subscribe({
      next: () => {
        this.enviando = false;
        this.ui.success(this.cadastro ? 'Conta criada. Bem-vindo!' : 'Login realizado.');
        const returnUrl = this.route.snapshot.queryParamMap.get('returnUrl');
        this.router.navigateByUrl(returnUrl || (this.auth.isStaff ? '/admin' : '/cardapio'));
      },
      error: e => {
        this.enviando = false;
        this.erro = errorMessage(e, this.cadastro
          ? 'Nao foi possivel cadastrar.' : 'E-mail ou senha invalidos.');
      }
    });
  }
}
