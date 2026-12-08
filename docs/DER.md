# DER — Comanda Digital

```mermaid
erDiagram
    USUARIO ||--o{ PEDIDO : faz
    USUARIO ||--o{ PEDIDO_COMPRA : registra
    USUARIO ||--o{ ESTOQUE_MOVIMENTACAO : registra
    CATEGORIA ||--o{ PRATO : agrupa
    PRATO ||--|| FICHA_TECNICA : possui
    FICHA_TECNICA ||--|{ FICHA_TECNICA_ITEM : contem
    INGREDIENTE ||--o{ FICHA_TECNICA_ITEM : compoe
    PEDIDO ||--|{ PEDIDO_ITEM : contem
    PRATO ||--o{ PEDIDO_ITEM : vendido_em
    PEDIDO ||--o{ PEDIDO_STATUS_HISTORICO : registra
    FORNECEDOR ||--o{ FORNECEDOR_PRODUTO : oferece
    INGREDIENTE ||--o{ FORNECEDOR_PRODUTO : ofertado
    FORNECEDOR ||--o{ PEDIDO_COMPRA : recebe
    PEDIDO_COMPRA ||--|{ PEDIDO_COMPRA_ITEM : contem
    INGREDIENTE ||--o{ PEDIDO_COMPRA_ITEM : comprado
    INGREDIENTE ||--o{ ESTOQUE_MOVIMENTACAO : movimenta
    PEDIDO ||--o{ ESTOQUE_MOVIMENTACAO : baixa_estorno
    PEDIDO_COMPRA ||--o{ ESTOQUE_MOVIMENTACAO : entrada
    FORNECEDOR ||--o{ FORNECEDOR_PRODUTO_HISTORICO : precos
    INGREDIENTE ||--o{ FORNECEDOR_PRODUTO_HISTORICO : precos
```

![DER](der.svg)
