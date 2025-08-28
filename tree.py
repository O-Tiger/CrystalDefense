import os

# === CONFIGURAÇÃO ===
project_path = "C:\\Users\\Paulo\\OneDrive\\Documents\\Projetos\\Minecraft\\Plugins\\CrystalDefense"  # coloque aqui o caminho direto

# === FUNÇÃO PARA GERAR ÁRVORE ===
def build_tree(startpath):
    tree = ""
    for root, dirs, files in os.walk(startpath):
        level = root.replace(startpath, "").count(os.sep)
        indent = "│   " * (level)
        tree += f"{indent}├── {os.path.basename(root)}/\n"
        subindent = "│   " * (level + 1)
        for f in files:
            tree += f"{subindent}├── {f}\n"
    return tree

# === GERAR E IMPRIMIR ÁRVORE ===
print(build_tree(project_path))
