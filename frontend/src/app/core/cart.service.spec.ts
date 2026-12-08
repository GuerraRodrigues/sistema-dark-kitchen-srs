import { CartService } from './cart.service';

describe('CartService', () => {
  let cart: CartService;
  beforeEach(() => { localStorage.clear(); cart = new CartService(); });

  it('adiciona, soma quantidade do mesmo item e calcula subtotal', () => {
    cart.add({ pratoId: 1, nome: 'Pizza', preco: 50 });
    cart.add({ pratoId: 1, nome: 'Pizza', preco: 50 }, 2);
    cart.add({ pratoId: 2, nome: 'Suco', preco: 10, observacoes: 'sem acucar' });
    expect(cart.items.length).toBe(2);
    expect(cart.count).toBe(4);
    expect(cart.subtotal).toBe(160);
  });

  it('separa itens com observacoes diferentes', () => {
    cart.add({ pratoId: 1, nome: 'Pizza', preco: 50, observacoes: 'sem cebola' });
    cart.add({ pratoId: 1, nome: 'Pizza', preco: 50 });
    expect(cart.items.length).toBe(2);
  });

  it('altera quantidade, remove com zero e persiste em localStorage', () => {
    cart.add({ pratoId: 1, nome: 'Pizza', preco: 50 });
    cart.setQuantity(0, 3);
    expect(cart.subtotal).toBe(150);
    expect(new CartService().count).toBe(3);
    cart.setQuantity(0, 0);
    expect(cart.items.length).toBe(0);
  });

  it('remove e limpa', () => {
    cart.add({ pratoId: 1, nome: 'Pizza', preco: 50 });
    cart.add({ pratoId: 2, nome: 'Suco', preco: 10 });
    cart.remove(0);
    expect(cart.items[0].pratoId).toBe(2);
    cart.clear();
    expect(cart.count).toBe(0);
    expect(localStorage.getItem('dk_carrinho')).toBe('[]');
  });
});
