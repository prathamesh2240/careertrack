# CareerTrack Production Deployment Guide

Deploy CareerTrack across **GitHub + Neon PostgreSQL + Render + Vercel**.

---

## Step 1: Push Project to GitHub

From `c:\Users\prath\Project\CareerTrack`:

```powershell
git add .
git commit -m "feat: initial full-stack CareerTrack platform"

# Option A: Create & push repo with GitHub CLI
gh auth login
gh repo create careertrack --public --source=. --remote=origin --push

# Option B: Push to an existing empty GitHub repo
git branch -M main
git remote add origin https://github.com/<your-username>/careertrack.git
git push -u origin main
```

---

## Step 2: Create Free Database on Neon PostgreSQL

1. Sign in at https://neon.tech and click **New Project** (e.g. `careertrack-db`).
2. In the Neon dashboard, click **Connect** and note your host, database name (usually `neondb`), user, and password.
3. Format the **JDBC URL** (do **not** put `username:password@` inside the JDBC URL):
   ```text
   jdbc:postgresql://<your-neon-host>/<your-db-name>?sslmode=require
   ```
   Example:
   ```text
   jdbc:postgresql://ep-cool-rain-123456.ap-southeast-1.aws.neon.tech/neondb?sslmode=require
   ```

---

## Step 3: Deploy Backend on Render

1. Sign in at https://dashboard.render.com.
2. Click **New +** → **Blueprint** (to use [render.yaml](../render.yaml)) or **Web Service** → connect your `careertrack` GitHub repository.
3. If creating manually as a **Web Service**:
   - **Root Directory:** `backend`
   - **Runtime:** `Docker`
   - **Dockerfile Path:** `./Dockerfile`
   - **Health Check Path:** `/actuator/health`
4. Set these **Environment Variables** on Render:
   | Key | Value |
   |-----|-------|
   | `SPRING_PROFILES_ACTIVE` | `prod` |
   | `PORT` | `8080` |
   | `DATABASE_URL` | `jdbc:postgresql://<your-neon-host>/<db>?sslmode=require` |
   | `DATABASE_USERNAME` | `<your-neon-username>` |
   | `DATABASE_PASSWORD` | `<your-neon-password>` |
   | `JWT_SECRET` | Generate a random 32+ char Base64 string (or let `render.yaml` auto-generate) |
   | `CORS_ALLOWED_ORIGINS` | `http://localhost:5173` (update with your Vercel URL in Step 5) |
   | `SEED_DEMO_DATA` | `true` |
5. Deploy and verify `https://<your-render-service>.onrender.com/actuator/health` returns `{"status":"UP"}` and `https://<your-render-service>.onrender.com/swagger-ui.html` loads.

---

## Step 4: Deploy Frontend on Vercel

1. Sign in at https://vercel.com → **Add New...** → **Project** → import your `careertrack` GitHub repository.
2. Configure build settings:
   - **Framework Preset:** `Vite`
   - **Root Directory:** `frontend`
   - **Build Command:** `npm run build`
   - **Output Directory:** `dist`
3. Add **Environment Variable**:
   | Name | Value |
   |------|-------|
   | `VITE_API_BASE_URL` | `https://<your-render-service>.onrender.com/api` |
4. Click **Deploy**. (`frontend/vercel.json` is already configured for React Router SPA rewrites.)

---

## Step 5: Connect CORS & Update README Links

1. Copy your live Vercel URL (e.g. `https://careertrack-xyz.vercel.app`).
2. In **Render → Environment**, update `CORS_ALLOWED_ORIGINS` to:
   ```text
   https://careertrack-xyz.vercel.app,http://localhost:5173
   ```
3. Save changes on Render (triggers an automatic redeploy).
4. Open your live Vercel URL and test **Try Demo Account** (`demo@careertrack.dev` / `Demo@1234`) or register a new account.
