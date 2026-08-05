# Git Push Guide - JWT Authentication Template

## 🎯 Quick Guide to Push This Template to Git

### Option 1: Create New Repository on GitHub (Recommended)

#### Step 1: Initialize Git Repository Locally
```bash
# Navigate to template directory
cd C:\Users\Chris\Desktop\ConnectAfri\JWT_Authentication_Template

# Initialize git
git init

# Add all files
git add .

# Create first commit
git commit -m "Initial commit: JWT Authentication Template with Rich Domain Model"
```

#### Step 2: Create Repository on GitHub
1. Go to https://github.com
2. Click "+" → "New repository"
3. Repository name: `JWT_Authentication_Template` (or your preferred name)
4. Description: "Enterprise-grade JWT authentication template with Rich Domain Model"
5. **Do NOT** check "Initialize with README" (we already have one)
6. Click "Create repository"

#### Step 3: Link and Push
```bash
# Add remote (replace YOUR_USERNAME with your GitHub username)
git remote add origin https://github.com/YOUR_USERNAME/JWT_Authentication_Template.git

# Rename branch to main (if needed)
git branch -M main

# Push to GitHub
git push -u origin main
```

---

### Option 2: Push to Existing Repository

If you already have a repository:

```bash
cd C:\Users\Chris\Desktop\ConnectAfri\JWT_Authentication_Template

# Initialize git
git init

# Add all files
git add .

# Commit
git commit -m "Initial commit: JWT Authentication Template"

# Add your existing remote repository
git remote add origin https://github.com/YOUR_USERNAME/YOUR_REPO.git

# Push
git push -u origin main
```

---

### Option 3: Add as Subdirectory to Existing Repo

If you want to add this template to your existing ConnectAfri project:

```bash
# Navigate to the parent directory
cd C:\Users\Chris\Desktop\ConnectAfri

# If not already a git repo, initialize
git init

# Add all files
git add .

# Commit
git commit -m "Add JWT Authentication Template with Rich Domain Model"

# Add remote (if not already added)
git remote add origin https://github.com/YOUR_USERNAME/ConnectAfri.git

# Push
git push -u origin main
```

---

## 📋 Common Git Commands

### Check Status
```bash
git status
```

### See What Changed
```bash
git diff
```

### View Commit History
```bash
git log --oneline -10
```

### Create New Branch
```bash
git checkout -b feature/new-feature
```

### Push to Different Branch
```bash
git push origin your-branch-name
```

---

## 🔐 Authentication Options

### Option 1: HTTPS with Personal Access Token
1. Go to GitHub → Settings → Developer settings → Personal access tokens
2. Generate new token (classic)
3. Select scopes: `repo` (full control)
4. Copy the token
5. Use token as password when pushing:
   ```bash
   git push -u origin main
   Username: your_username
   Password: your_personal_access_token
   ```

### Option 2: SSH (More Secure)
```bash
# Generate SSH key
ssh-keygen -t ed25519 -C "your_email@example.com"

# Add to SSH agent
eval "$(ssh-agent -s)"
ssh-add ~/.ssh/id_ed25519

# Copy public key
cat ~/.ssh/id_ed25519.pub
# Add this key to GitHub → Settings → SSH and GPG keys

# Use SSH remote URL
git remote set-url origin git@github.com:YOUR_USERNAME/YOUR_REPO.git
```

---

## 📝 Good Commit Message Format

```bash
# Feature
git commit -m "feat: Add Rich Domain Model support to template"

# Fix
git commit -m "fix: Remove unused newBalance variable"

# Documentation
git commit -m "docs: Update DOMAIN_MODEL_EXPLAINED with examples"

# Cleanup
git commit -m "chore: Remove redundant documentation files"

# Refactor
git commit -m "refactor: Implement business methods in Account entity"
```

---

## 🚀 Complete Example Workflow

```bash
# 1. Navigate to template
cd C:\Users\Chris\Desktop\ConnectAfri\JWT_Authentication_Template

# 2. Initialize Git
git init

# 3. Add all files
git add .

# 4. Check what will be committed
git status

# 5. Create commit
git commit -m "Initial commit: JWT Authentication Template

- JWT authentication with secure cookies
- Rich Domain Model support
- Enterprise patterns (config properties, service interfaces)
- Comprehensive documentation
- Audit fields and optimistic locking
- Profile-based configuration (dev/prod)"

# 6. Add remote repository
git remote add origin https://github.com/YOUR_USERNAME/JWT_Authentication_Template.git

# 7. Push to GitHub
git push -u origin main
```

---

## ⚠️ Important Notes

### Files to Ignore (Already in .gitignore)
- `*.class` files
- `target/` directory
- IDE files (`.idea/`, `.vscode/`)
- Log files (`*.log`)
- OS files (`.DS_Store`, `Thumbs.db`)

### What's Already Included
✅ All source code
✅ Configuration files
✅ Documentation
✅ Properties files

### What to Exclude
❌ Passwords or secrets (use environment variables)
❌ Local IDE settings
❌ Build artifacts
❌ Log files

---

## 🔄 Updating After Changes

After making changes to the template:

```bash
# 1. Check what changed
git status

# 2. Add specific files
git add src/main/java/com/example/User.java
git add README.md

# Or add everything
git add .

# 3. Commit with message
git commit -m "feat: Add user status management methods"

# 4. Push to GitHub
git push
```

---

## 🌿 Branch Strategy (Optional)

```bash
# Create feature branch
git checkout -b feature/add-email-verification

# Make changes...
git add .
git commit -m "feat: Add email verification feature"

# Push feature branch
git push -u origin feature/add-email-verification

# Merge to main (after testing)
git checkout main
git merge feature/add-email-verification
git push
```

---

## 🆘 Troubleshooting

### Problem: "fatal: not a git repository"
**Solution:** Run `git init` first

### Problem: "Permission denied (publickey)"
**Solution:** Set up SSH keys or use HTTPS with personal access token

### Problem: "Repository not found"
**Solution:** Check the remote URL: `git remote -v`

### Problem: "Updates were rejected"
**Solution:** Pull first: `git pull origin main --rebase`

### Problem: "Conflict"
**Solution:** Resolve conflicts manually, then:
```bash
git add .
git commit -m "Resolve merge conflicts"
git push
```

---

## ✅ Verification

After pushing, verify on GitHub:
1. Go to your repository URL
2. Check that all files are present
3. Verify README.md displays correctly
4. Check recent commits

---

## 📞 Need Help?

- **Git Documentation:** https://git-scm.com/doc
- **GitHub Guides:** https://guides.github.com
- **Common Commands:** https://training.github.com/downloads/github-git-cheat-sheet/

---

**Ready to push? Start with Step 1 above!** 🚀
