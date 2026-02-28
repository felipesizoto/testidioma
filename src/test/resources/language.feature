# language: pt
Funcionalidade: Alteração de idioma da plataforma

Cenário: Validar mudança de idioma para English e identificar bug no filtro Categorias
  Dado que acesso o site da plataforma
  E que estou logado com email "E-MAIL" e senha "SENHA"
  Quando abro o menu do usuário
  E altero o idioma para English
  Então valido que a Timeline mudou para English
  E valido que o filtro Categorias mudou para English
  E fecho o navegador