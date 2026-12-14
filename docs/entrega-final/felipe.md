# Instruções para Felipe

Issue: [#99](https://github.com/AyrtonSanabio/TrabalhoEngenhariaSoftware/issues/99). Ficha4. Smell: **Métodos Longos**. Prazo15/12; auditoria16/12. O sistema e o README já foram atualizados; suas alterações não foram feitas antecipadamente. As evidências originais estão em `fichas.json`, referência c98e28c.

Arquivo exclusivo: `src/main/java/br/com/f2a/concessionaria/controller/VendedorController.java`.

Extrair validação de campos obrigatórios e aplicação dos opcionais em cadastrarVendedor para métodos privados. Preservar a ordem: código/nome/CPF, normalização, CPF normalizado vazio, código duplicado, construção, opcionais e salvar. Manter mensagens, normalização e conversões. Não modificar atualizarVendedor ou autenticação.

Use sua identidade legítima. Não altere asserções. Não implemente novas funções nem correções de bug no commit da ficha. Testes relevantes: suíte inteira, incluindo PersistenciaJdbcTest/VendedorControllerTest; comando `mvn test`, conforme README. Publicação serial: **Ayrton primeiro, Felipe depois**, sempre combinando pelo grupo. Os arquivos são independentes, mas os commits precisam entrar em ordem na main.

```powershell
git switch main
git pull --ff-only origin main
git config user.name
git config user.email
mvn test
# Realizar somente a alteração da ficha no arquivo indicado.
git diff -- src/main/java/br/com/f2a/concessionaria/controller/VendedorController.java
mvn test
git fetch origin
git rev-list --left-right --count HEAD...origin/main
# Neste ponto deve mostrar 0 0. Se não, pare e combine a atualização.
git add src/main/java/br/com/f2a/concessionaria/controller/VendedorController.java
git commit -m "Ficha 4: extração de método (métodos longos em VendedorController.cadastrarVendedor)" -m "Resolve #99"
mvn test
git fetch origin
git merge-base --is-ancestor origin/main HEAD
# Só prossiga se o comando anterior terminar com código 0.
git push origin main
git rev-parse HEAD
```

Se algum teste falhar, não publique. Se a branch divergir, não use force, rebase ou merge; avise André antes de prosseguir. Não inclua dados locais nem outras alterações no commit.

Envie a André o hash completo, o log dos testes antes/depois/após commit e confirme suas três contribuições CP7. Não invente resultado na ficha: André completa a documentação após verificar seu commit. Também confirme nome completo e identidades usadas. O mesmo PDF final precisa ser enviado individualmente por você ao Classroom até17/12 às15h.

## Base liberada em 14/12

Última rodada de código: fcd29ec;311 testes, zero falhas/erros/ignorados e85,78% de linhas no clone limpo. Driver SQLite JDBC3.55.0.0. Faça o pull também dos commits seguintes de documentação. Seu arquivo continua idêntico a c98e28c; evidência, linha e refactoring da ficha permanecem válidos. Use JDK21 e Maven3.9+, conforme README. Não precisa repetir as correções de André.
