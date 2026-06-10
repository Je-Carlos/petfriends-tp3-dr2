# Context Map do Ecossistema Pet Friends

Este documento registra hipóteses estratégicas para a colaboração entre a equipe
de Gestão de Veterinários e as demais equipes da Pet Friends. Os limites e
relacionamentos devem ser validados entre as equipes antes de serem tratados
como contratos organizacionais definitivos.

## Bounded Contexts e subdomínios

| Bounded Context | Classificação | Justificativa |
| --- | --- | --- |
| Gestão de Veterinários | Principal | Mantém credenciamento, especialidades, situação profissional e disponibilidade. A qualidade dessas regras diferencia a prestação de serviços veterinários da rede. |
| Agendamento de Serviços | Principal | Coordena reserva de horários, escolha de profissional e confirmação do atendimento. É diretamente responsável pela experiência e pela receita de serviços. |
| E-commerce | Principal | Concentra descoberta, carrinho e venda digital de produtos, sendo um canal relevante de receita e diferenciação comercial. |
| Assinaturas e Benefícios | Principal | Modela planos recorrentes, elegibilidade e benefícios exclusivos, sustentando retenção e receita previsível. |
| Lojas e Franquias | Suporte | Fornece cadastro, região de atendimento e loja responsável por CEP. É essencial à operação, mas não representa isoladamente o diferencial veterinário. |
| Catálogo de Produtos e Serviços | Suporte | Padroniza produtos, serviços e especialidades comercializáveis para consumo por E-commerce, Assinaturas e Agendamento. |
| Clientes e Pets | Suporte | Mantém responsáveis, animais e dados necessários ao atendimento. Apoia os fluxos principais sem ser o foco deste contexto. |
| Identidade e Acesso | Genérico | Autenticação, autorização e gestão de credenciais são capacidades amplamente disponíveis em soluções de mercado. |
| Pagamentos | Genérico | Autorização, captura e estorno seguem padrões comuns e podem ser delegados a provedores especializados. |
| Notificações | Genérico | Envio de e-mail, SMS e mensagens é uma capacidade transversal, substituível por serviços especializados. |

O Conselho Federal de Medicina Veterinária, incluindo seus conselhos regionais,
é um **sistema externo**. Ele não é um subdomínio interno da Pet Friends, mas é
uma fonte oficial para validar a situação profissional associada ao CRMV.

## Mapa de Contexto

As setas `A --> B` indicam que `A` é fornecedor upstream e `B` é cliente
downstream, exceto nos relacionamentos marcados explicitamente como
`Partnership`.

```mermaid
flowchart LR
    LOJAS["Lojas e Franquias<br/>Suporte"]
    VET["Gestão de Veterinários<br/>Principal"]
    AG["Agendamento de Serviços<br/>Principal"]
    CAT["Catálogo de Produtos e Serviços<br/>Suporte"]
    CLI["Clientes e Pets<br/>Suporte"]
    ECOM["E-commerce<br/>Principal"]
    ASS["Assinaturas e Benefícios<br/>Principal"]
    PAG["Pagamentos<br/>Genérico"]
    IAM["Identidade e Acesso<br/>Genérico"]
    NOT["Notificações<br/>Genérico"]
    CFMV["CFMV/CRMVs<br/>Sistema externo"]

    LOJAS -->|"Customer-Supplier<br/>REST"| VET
    VET -->|"Customer-Supplier<br/>gRPC"| AG
    CAT -->|"Customer-Supplier<br/>REST"| AG
    CLI -->|"Customer-Supplier<br/>REST"| AG
    CAT -->|"Customer-Supplier<br/>REST"| ECOM
    CLI -->|"Customer-Supplier<br/>REST"| ECOM
    PAG -->|"Customer-Supplier<br/>API do provedor"| ECOM
    PAG -->|"Customer-Supplier<br/>API do provedor"| ASS
    IAM -->|"Customer-Supplier<br/>OIDC/OAuth 2.0"| VET
    IAM -->|"Customer-Supplier<br/>OIDC/OAuth 2.0"| AG
    CFMV -->|"Upstream externo<br/>SOAP + ACL"| VET
    VET -->|"Eventos de domínio"| NOT
    AG -->|"Eventos de domínio"| NOT
    ECOM <-->|"Partnership<br/>ofertas e benefícios"| ASS
```
## Relacionamentos estratégicos

### Gestão de Veterinários e Agendamento

Gestão de Veterinários é o fornecedor upstream dos dados profissionais, da
disponibilidade e da aptidão para consulta. Agendamento é o cliente downstream e
influencia a evolução do contrato por representar seu consumidor principal.
Aplica-se **Customer-Supplier**, com contrato gRPC versionado e publicado pela
equipe de Veterinários.

### Lojas e Franquias e Gestão de Veterinários

Lojas e Franquias fornece a existência da unidade e a resolução da loja
responsável por CEP. Gestão de Veterinários é cliente desses dados para associar
profissionais e pesquisar disponibilidade regional. Aplica-se
**Customer-Supplier** por API REST.

### CFMV/CRMVs e Gestão de Veterinários

O Conselho é upstream e controla seu próprio modelo e protocolo. Como a Pet
Friends não pode negociar sua linguagem, Gestão de Veterinários protege o
domínio com uma **Anticorruption Layer**. A ACL traduz estados externos como
`REGULAR`, `SUSPENSO` e `EXPIRADO` para estados internos e impede que XML, SOAP
ou códigos do Conselho atravessem a porta da aplicação.

### E-commerce e Assinaturas

Esses contextos precisam coordenar ofertas, descontos e elegibilidade de
benefícios. A hipótese é de **Partnership**, com planejamento conjunto e
responsabilidade compartilhada pelos contratos. Esse relacionamento deve ser
reavaliado se uma equipe passar a definir unilateralmente o modelo consumido
pela outra.

### Notificações

Notificações é downstream dos eventos produzidos pelos contextos principais.
Gestão de Veterinários não depende de confirmação síncrona para concluir seus
casos de uso. Na entrega acadêmica, o adapter registra os eventos em log; broker
e Outbox Pattern são evoluções planejadas.

## Estratégias de comunicação e integração

| Fornecedor | Cliente | Padrão | Comunicação e contrato | Dados e responsabilidade | Resiliência e evolução |
| --- | --- | --- | --- | --- | --- |
| Gestão de Veterinários | Agendamento | Customer-Supplier | gRPC síncrono; Protobuf `petfriends.veterinarios.v1` | Obtenção de profissional, disponibilidade por loja/período e aptidão. Veterinários é dono do contrato publicado. | Deadline no cliente, códigos gRPC canônicos e evolução compatível dos campos Protobuf. |
| Lojas e Franquias | Gestão de Veterinários | Customer-Supplier | REST síncrono sob `/api/v1` | Existência da loja e loja responsável por CEP. Lojas é dona dos identificadores e regiões. | Timeout de 2 segundos, tradução de falhas para indisponibilidade e validação de respostas. |
| CFMV/CRMVs | Gestão de Veterinários | ACL | SOAP síncrono; WSDL e namespace versionado | Número/UF do CRMV e situação oficial. A ACL é dona da tradução para o modelo interno. | Timeout de 2 segundos, XML processado com segurança, auditoria do resultado e falha externa isolada. |
| Gestão de Veterinários | Notificações | Customer-Supplier assíncrono | Eventos de domínio com nome, `eventId`, `aggregateId` e instante | Cadastro, validação e atualização de disponibilidade. O produtor define o fato ocorrido. | Consumidores idempotentes por `eventId`; broker e Outbox quando a integração assíncrona for implantada. |
| Catálogo | Agendamento e E-commerce | Customer-Supplier | REST síncrono e OpenAPI | Serviços, especialidades e produtos comercializáveis. Catálogo é dono da oferta publicada. | Cache de leitura, timeout e versionamento `/api/v1`; detalhes ficam a cargo das equipes relacionadas. |
| Clientes e Pets | Agendamento e E-commerce | Customer-Supplier | REST síncrono | Identidade do cliente, pets e dados mínimos necessários aos casos de uso. | Compartilhar somente identificadores e dados contratuais, sem replicar o modelo inteiro. |
| E-commerce | Assinaturas | Partnership | APIs e eventos definidos conjuntamente | Elegibilidade, benefícios aplicados e ofertas associadas a planos. | Compatibilidade negociada, testes de contrato e implantação coordenada. |
| Identidade e Acesso | Contextos internos | Customer-Supplier | OIDC/OAuth 2.0 | Identidade autenticada, escopos e papéis. IAM é dono das credenciais. | Tokens de curta duração, validação local de assinatura e indisponibilidade sem exposição de credenciais. |
| Pagamentos | E-commerce e Assinaturas | Customer-Supplier | API síncrona do provedor e webhooks | Autorização, captura, estorno e confirmação financeira. | Chaves de idempotência, assinatura de webhooks e reconciliação assíncrona. |

## Contratos implementados nesta entrega

- **gRPC para Agendamento:** `src/main/proto/veterinarios.proto`, com obtenção,
  listagem de profissionais disponíveis e validação de aptidão.
- **SOAP para o Conselho:** `src/main/resources/wsdl/conselho-veterinaria.wsdl`
  e adapter protegido pela porta `ValidacaoProfissionalPort`.
- **REST para Lojas:** consulta de loja por identificador e resolução da loja
  responsável por CEP.
- **REST de Gestão de Veterinários:** API pública versionada sob
  `/api/v1/veterinarios`.
- **Eventos:** publicação estruturada em log como implementação acadêmica do
  port de eventos.

Os demais relacionamentos representam hipóteses para coordenação com as outras
equipes e não significam que todos esses contextos estejam implementados neste
repositório.
