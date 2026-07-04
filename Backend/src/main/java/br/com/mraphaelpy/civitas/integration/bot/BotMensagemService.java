package br.com.mraphaelpy.civitas.integration.bot;

import br.com.mraphaelpy.civitas.entity.enums.TipoOcorrencia;
import org.springframework.stereotype.Service;

@Service
public class BotMensagemService {

    public String obterBoasVindas(Plataforma plataforma) {
        return "Olá! 👋 Bem-vindo ao " + negrito("Civitas", plataforma) + " — seu canal direto com a prefeitura.\n\n" +
               "Aqui você pode registrar problemas urbanos de forma rápida. Juntos, fazemos nossa cidade melhor! 🏙️\n\n" +
               obterMenuOpcoes(plataforma);
    }

    public String obterMenuOpcoes(Plataforma plataforma) {
        return "📋 " + negrito("O que você quer reportar?", plataforma) + "\n" +
               "Digite o número da opção:\n\n" +
               "1️⃣  Buraco na via / asfalto danificado\n" +
               "2️⃣  Descarte irregular de lixo / entulho\n" +
               "3️⃣  Vazamento de água ou esgoto\n" +
               "4️⃣  Iluminação pública / poste apagado\n" +
               "5️⃣  Alagamento / enchente\n" +
               "6️⃣  Animal em situação de risco / Solto\n\n" +
               italico("A qualquer momento, envie " + negrito("cancelar", plataforma) + " para sair.", plataforma);
    }

    public String obterMensagemOpcaoInvalida(Plataforma plataforma) {
        return "❓ Não reconheci essa opção.\n\n" +
               "Por favor, digite apenas o " + negrito("número", plataforma) + " correspondente ao problema:\n" +
               obterMenuOpcoes(plataforma);
    }

    public String obterMensagemPedeLocalizacao(TipoOcorrencia tipo, Plataforma plataforma) {
        if (plataforma == Plataforma.TELEGRAM) {
            return "✅ Entendido! Tipo registrado: " + negrito(formatarTipo(tipo), plataforma) + " " + emojiTipo(tipo) + "\n\n" +
                   "📍 " + negrito("Pressione o botão abaixo para compartilhar sua localização.", plataforma) + "\n\n" +
                   italico("Quanto mais preciso, mais rápido o atendimento!", plataforma);
        }
        return "✅ Entendido! Tipo registrado: " + negrito(formatarTipo(tipo), plataforma) + " " + emojiTipo(tipo) + "\n\n" +
               "📍 " + negrito("Agora me informe a localização do problema.", plataforma) + "\n\n" +
               "Você pode:\n" +
               "• Digitar o endereço (ex: Rua das Flores, 123)\n" +
               "• Enviar sua localização pelo app\n\n" +
               italico("Quanto mais preciso, mais rápido o atendimento!", plataforma);
    }

    public String obterMensagemPedeFoto(Plataforma plataforma) {
        return "📸 " + negrito("Ótimo! Localização registrada.", plataforma) + "\n\n" +
               "Deseja enviar uma " + negrito("foto", plataforma) + " do problema?\n\n" +
               "Responda:\n" +
               negrito("1", plataforma) + " ✅ — Enviar foto\n" +
               negrito("2", plataforma) + " ❌ — Pular foto";
    }

    public String obterMensagemLocalizacaoInvalida(Plataforma plataforma) {
        if (plataforma == Plataforma.TELEGRAM) {
            return "📍 Use o botão abaixo para compartilhar sua localização.";
        }
        return "📍 Não consegui identificar a localização.\n\n" +
               "Por favor, " + negrito("digite o endereço", plataforma) + " em texto ou envie sua localização pelo app.";
    }

    public String obterMensagemFotoInvalida(Plataforma plataforma) {
         return "📸 Opção inválida para foto.\n\n" +
             "Responda " + negrito("1", plataforma) + " para enviar foto ou " + negrito("2", plataforma) + " para pular.";
        }

        public String obterMensagemEnvieFotoAgora(Plataforma plataforma) {
         return "📷 Perfeito! Agora envie a foto do problema.";
    }

    public String obterMensagemPedeDescricaoOpcional(Plataforma plataforma) {
        return "📝 Agora, deseja adicionar uma " + negrito("descrição", plataforma) + " do problema?\n\n" +
             "Responda:\n" +
             negrito("1", plataforma) + " ✅ — Adicionar descrição\n" +
             negrito("2", plataforma) + " ❌ — Pular descrição";
        }

        public String obterMensagemDescricaoOpcaoInvalida(Plataforma plataforma) {
         return "📝 Opção inválida para descrição.\n\n" +
             "Responda " + negrito("1", plataforma) + " para adicionar descrição ou " + negrito("2", plataforma) + " para pular.";
        }

        public String obterMensagemDigiteDescricao(Plataforma plataforma) {
         return "📝 Digite a descrição do problema em uma mensagem.";
    }

    public String obterMensagemDescricaoInvalida(Plataforma plataforma) {
        return "📝 Não consegui identificar a descrição.\n\n" +
             "Digite uma descrição em texto para continuar.";
    }

    public String obterResumoConfirmacao(SessaoBot sessao, Plataforma plataforma) {
        String localizacao = sessao.getEnderecoAproximado() != null
                ? sessao.getEnderecoAproximado()
                : "📍 " + sessao.getLatitude() + ", " + sessao.getLongitude();

        boolean fotoEnviada = sessao.getImagemUrl() != null
            || (sessao.getImagemDados() != null && sessao.getImagemDados().length > 0);
        String descricao = (sessao.getDescricaoFinal() != null && !sessao.getDescricaoFinal().isBlank())
            ? "📝 Descrição preenchida"
            : "📝 Sem descrição";
        String foto = fotoEnviada ? "📷 Foto enviada" : "📷 Sem foto";

        return "📋 " + negrito("Resumo do seu relatório:", plataforma) + "\n\n" +
               "🔹 " + negrito("Tipo:", plataforma) + " " + formatarTipo(sessao.getTipoSelecionado()) + " " + emojiTipo(sessao.getTipoSelecionado()) + "\n" +
               "🔹 " + negrito("Local:", plataforma) + " " + localizacao + "\n" +
               "🔹 " + negrito("Foto:", plataforma) + " " + foto + "\n" +
               "🔹 " + negrito("Descrição:", plataforma) + " " + descricao + "\n\n" +
               "Tudo certo? Responda:\n" +
               negrito("1", plataforma) + " ✅ — Confirmar e enviar\n" +
               negrito("2", plataforma) + " ❌ — Cancelar e começar de novo";
    }

    public String obterMensagemSucesso(String protocolo, Plataforma plataforma) {
        return "🎉 " + negrito("Ocorrência registrada com sucesso!", plataforma) + "\n\n" +
               "Seu protocolo de acompanhamento é: " + negrito(protocolo, plataforma) + "\n\n" +
               "Nossa equipe irá analisar e encaminhar para o setor responsável. " +
               "Guarde esse código para acompanhar o andamento! 👆\n\n" +
               italico("Obrigado por ajudar a melhorar nossa cidade!", plataforma) + " 🏙️";
    }

    public String obterMensagemErro(Plataforma plataforma) {
        return "😔 " + negrito("Ocorreu um erro ao registrar sua ocorrência.", plataforma) + "\n\n" +
               "Por favor, tente novamente em alguns instantes ou entre em contato com a prefeitura.";
    }

    public String obterMensagemCancelamento(Plataforma plataforma) {
        return "🚫 " + negrito("Operação cancelada.", plataforma) + "\n\n" +
               "Nenhuma ocorrência foi registrada. Se precisar de ajuda no futuro, é só me chamar! 😊";
    }

    public String obterMensagemConfirmacaoInvalida(Plataforma plataforma) {
        return "Por favor, responda " + negrito("1", plataforma) + " para confirmar ou " + negrito("2", plataforma) + " para cancelar.";
    }

    public String obterMensagemSessaoExpirada(Plataforma plataforma) {
        return "⏰ " + negrito("Sua sessão expirou por inatividade.", plataforma) + "\n\n" +
               obterBoasVindas(plataforma);
    }

    private String negrito(String texto, Plataforma plataforma) {
        return plataforma == Plataforma.TELEGRAM ? "<b>" + texto + "</b>" : "*" + texto + "*";
    }

    private String italico(String texto, Plataforma plataforma) {
        return plataforma == Plataforma.TELEGRAM ? "<i>" + texto + "</i>" : "_" + texto + "_";
    }

    public String formatarTipo(TipoOcorrencia tipo) {
        if (tipo == null) return "";
        return switch (tipo) {
            case BURACO     -> "Buraco / Pavimento Danificado";
            case LIXO       -> "Descarte Irregular de Lixo";
            case VAZAMENTO  -> "Vazamento de Água ou Esgoto";
            case ILUMINACAO -> "Iluminação Pública";
            case ALAGAMENTO -> "Alagamento / Enchente";
            case ANIMAL     -> "Animal em Situação de Risco";
        };
    }

    public String emojiTipo(TipoOcorrencia tipo) {
        if (tipo == null) return "";
        return switch (tipo) {
            case BURACO     -> "🕳️";
            case LIXO       -> "🗑️";
            case VAZAMENTO  -> "💧";
            case ILUMINACAO -> "💡";
            case ALAGAMENTO -> "🌊";
            case ANIMAL     -> "🐾";
        };
    }
}
