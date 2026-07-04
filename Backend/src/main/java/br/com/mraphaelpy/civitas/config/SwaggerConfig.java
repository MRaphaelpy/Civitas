package br.com.mraphaelpy.civitas.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {

    @Value("${server.port:8080}")
    private String serverPort;

    @Bean
    public OpenAPI civitasOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("🏙️ Civitas API")
                        .description("""
                                **Plataforma de Participação Cidadã Digital para Cidades Sustentáveis**
                                
                                A API Civitas permite que cidadãos registrem problemas urbanos como buracos,
                                lixo, vazamentos, iluminação e alagamentos, contribuindo para uma gestão
                                pública mais eficiente e transparente.
                                
                                ## Funcionalidades principais:
                                - 📍 Registro georreferenciado de ocorrências
                                - 🤖 Classificação automática por palavras-chave
                                - 📱 Integração com WhatsApp Business API
                                - 📊 Estatísticas e exportação de dados (JSON/CSV)
                                - 🔍 Busca por raio geográfico e bounding box
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Marcos Raphael")
                                .url("https://github.com/mraphaelpy")
                                .email("contato@civitas.app"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .externalDocs(new ExternalDocumentation()
                        .description("Documentação completa do projeto")
                        .url("https://github.com/mraphaelpy/civitas-api"))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:" + serverPort)
                                .description("Servidor de desenvolvimento local")
                ));
    }
}
