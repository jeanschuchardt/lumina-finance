# Desenvolvimento local

## Java

O projeto usa Java 25.

Versão OpenJDK baixada pelo SDKMAN:

```text
25.0.2-open
```

Para usar em um terminal:

```bash
sdk use java 25.0.2-open
```

No IntelliJ, configurar o Project SDK do projeto para Java 25.

## Maven

O ambiente possui configuração Maven corporativa em:

```text
/home/softvaro/.m2/settings.xml
```

Esse arquivo usa um mirror global:

```xml
<mirrorOf>*</mirrorOf>
```

Com isso, todas as dependências são buscadas no Nexus corporativo da
Porto. Essa configuração é útil para projetos corporativos, mas pode
impedir o download de dependências públicas modernas quando o Nexus não
estiver acessível ou não tiver os artefatos necessários.

Para projetos pessoais/open source, foi criado um settings público:

```text
/home/softvaro/.m2/settings-publico.xml
```

Conteúdo:

```xml
<settings xmlns="http://maven.apache.org/SETTINGS/1.0.0"
          xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
          xsi:schemaLocation="http://maven.apache.org/SETTINGS/1.0.0 https://maven.apache.org/xsd/settings-1.0.0.xsd">

  <localRepository>/home/softvaro/.m2/repository</localRepository>

</settings>
```

Esse arquivo não configura mirror corporativo. Assim, o Maven usa os
repositórios padrão, como Maven Central.

## Configuração no IntelliJ

Como o desenvolvimento normalmente será feito pelo IntelliJ, configurar
o Maven por projeto.

Para o projeto Lúmina Finance:

```text
File > Settings > Build, Execution, Deployment > Build Tools > Maven
```

Configurar:

```text
User settings file: /home/softvaro/.m2/settings-publico.xml
```

Manter o Maven home via SDKMAN:

```text
/home/softvaro/.sdkman/candidates/maven/current
```

Depois, usar o botão de reload no painel Maven do IntelliJ.

## Separação recomendada

Projetos corporativos:

```text
/home/softvaro/.m2/settings.xml
```

Projetos pessoais/open source:

```text
/home/softvaro/.m2/settings-publico.xml
```

Essa separação evita quebrar projetos da empresa e permite baixar
dependências públicas no Lúmina Finance.

## Observação sobre validação por terminal

Ao testar via terminal dentro do ambiente do Codex, o Maven conseguiu
usar o `settings-publico.xml` e tentou baixar do Maven Central.

O erro observado no terminal foi de permissão do sandbox para escrita em:

```text
/home/softvaro/.m2/repository
```

Esse erro é específico do ambiente sandbox usado pelo Codex e não
significa que o `settings-publico.xml` esteja inválido.

