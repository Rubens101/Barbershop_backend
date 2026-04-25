import os
import xml.etree.ElementTree as ET

# O Maven agora gera isso na raiz, dentro de target
report_path = "target/surefire-reports"
readme_path = "README.md"

def generate_report():
    if not os.path.exists(report_path):
        print(f"Diretório {report_path} não encontrado!")
        return

    total_tests = 0
    failures = 0
    errors = 0
    skipped = 0

    # Busca todos os arquivos XML de resultado
    for file in os.listdir(report_path):
        if file.endswith(".xml"):
            tree = ET.parse(os.path.join(report_path, file))
            root = tree.getroot()
            total_tests += int(root.attrib.get('tests', 0))
            failures += int(root.attrib.get('failures', 0))
            errors += int(root.attrib.get('errors', 0))
            skipped += int(root.attrib.get('skipped', 0))

    # Cria a tabela em Markdown
    report_content = f"""
## 📊 Relatório Automatizado de Testes
| Status | Total | Sucesso | Falhas | Erros | Pulados |
| :--- | :--- | :--- | :--- | :--- | :--- |
| ✅ Finalizado | {total_tests} | {total_tests - failures - errors} | {failures} | {errors} | {skipped} |

*Relatório atualizado automaticamente via GitHub Actions.*
"""

    # Escreve no README (substituindo o conteúdo ou adicionando no fim)
    with open(readme_path, "w", encoding="utf-8") as f:
        f.write("# Flux Barbearia - API\n") # Título do seu projeto
        f.write(report_content)
    
    print("README atualizado com sucesso!")

if __name__ == "__main__":
    generate_report()