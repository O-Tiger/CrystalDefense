import os
import fnmatch

# === CONFIGURAÇÃO ===
project_path = "C:\\Users\\Paulo\\OneDrive\\Documents\\Projetos\\Minecraft\\Plugins\\CrystalDefense" 

# Itens a serem ignorados (pode usar padrões, como no .gitignore)
ignore_patterns = [
    ".git",
    "__pycache__",
    "*.pyc",
    "node_modules",
    ".env",
    "README.md", 
    ".sample",
    ".gitattributes",
    ".gitignore",
    "target",
    "*.py", 
    ".zip"
]

# === FUNÇÃO PARA VERIFICAR SE ALGO DEVE SER IGNORADO ===
def is_ignored(name):
    for pattern in ignore_patterns:
        if fnmatch.fnmatch(name, pattern):
            return True
    return False

# === FUNÇÃO PARA GERAR ÁRVORE ===
def build_tree(startpath):
    tree = ""
    for root, dirs, files in os.walk(startpath):
        # Filtra diretórios ignorados (in-place no 'dirs' para evitar descer neles)
        dirs[:] = [d for d in dirs if not is_ignored(d)]
        # Filtra arquivos ignorados
        files = [f for f in files if not is_ignored(f)]

        level = root.replace(startpath, "").count(os.sep)
        indent = "│   " * level
        tree += f"{indent}├── {os.path.basename(root)}/\n"
        subindent = "│   " * (level + 1)
        for f in files:
            tree += f"{subindent}├── {f}\n"
    return tree

# === GERAR E IMPRIMIR ÁRVORE ===
print(build_tree(project_path))
