# 📱 Como Ligar o Robô do WhatsApp (Meta API)

Seu código Java já está perfeitamente interligado (via `WhatsAppService.java`). Você só precisa habilitar a conexão da Meta (Facebook) para a sua máquina local.

## Passo 1: Libere sua máquina para a Internet (Ngrok)
Como o Facebook não consegue enxergar o seu `localhost` (sua máquina particular), você precisa de um túnel provisório que crie um link público na internet apontando para o seu projeto Java.

1. Baixe o [Ngrok](https://ngrok.com/) (se não tiver).
2. Abra o terminal e rode o comando na sua porta do Java:
   ```bash
   ngrok http 8081
   ```
3. O Ngrok vai te dar um link verde parecido com este: `https://abcd-1234.ngrok-free.app`
4. Deixe essa tela **aberta**.

## Passo 2: Crie a Máquina no Facebook Developers
1. Acesse: [https://developers.facebook.com/](https://developers.facebook.com/) e faça login.
2. Vá em **Meus Aplicativos** (My Apps) -> **Criar Aplicativo**.
3. Escolha o tipo **"Outro" (Other)** -> **"Empresa" (Business)**.
4. Dê um nome (ex: *Civitas API*).
5. Na página principal do App, role para baixo e encontre o **WhatsApp** e clique em **Configurar (Set up)**.

## Passo 3: Conectar o Webhook (O "Ouvido" da sua API)
1. No menu da esquerda, vá em **WhatsApp** -> **Configuração da API (Configuration)**.
2. Em *Webhook*, clique em **Editar**.
3. **URL de Retorno (Callback URL)**: Cole a URL do seu Ngrok adicionando as rotas da sua classe do controller. Deve ficar exatamente assim:
   `https://abcd-1234.ngrok-free.app/webhook/whatsapp`
4. **Token de Verificação (Verify Token)**: Escreva `civitas-verify-token` (é o token cravado no seu `application.yml`).
5. Clique em **Verificar e Salvar**. A Meta vai dar um "ping" no seu Java. Se retornar OK, ele salva!
6. Na frente de "Webhook fields", clique em **Gerenciar (Manage)** e marque a caixa em **`messages`** (Inscrever-se/Subscribe). Isso diz à Meta para avisar o seu Java sempre que alguém mandar mensagem.

## Passo 4: Pegar os Tokens e Injetar no Java
1. Vá no menu **WhatsApp** -> **Configuração da API (API Setup)**.
2. Copie o **Número de Telefone de Teste ID (Phone Number ID)**.
3. Copie o gigante **Token de Acesso Temporário (Temporary Access Token)**.
4. Abra o seu `application.yml` no projeto Spring Boot.
5. Edite a sessão do WhatsApp com os seus dados:
   ```yaml
   whatsapp:
     enabled: true # Mude isso para TRUE
     phone-id: "COLE_O_ID_DO_PHONE_AQUI"
     token: "COLE_O_TOKEN_GIGANTE_AQUI"
   ```

## Passo 5: TESTE NA PRÁTICA!
1. Reinicie sua aplicação Java para ela ler o `enabled: true` novo.
2. Na aba da API do WhatsApp no Meta onde você copiou os dados, no canto direito você vai ver que eles te dão um número de WhatsApp de Teste. Adicione um número real seu na caixinha **"To" (Para)** para desbloquear testes no seu celular particular.
3. Pegue seu celular, mande uma mensagem "olá" ou uma **Foto** qualquer para o número do WhatsApp Teste deles de negócio.
4. Olhe a sua IDE rodando! A mágica vai acontecer, a foto vai ser salva, e a ocorrência criada no banco com seu telefone.
