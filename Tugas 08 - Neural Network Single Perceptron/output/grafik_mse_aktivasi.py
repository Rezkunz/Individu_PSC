# Grafik MSE validasi Single Perceptron per fungsi aktivasi dan learning rate.
# Data: data/kelulusan_mahasiswa_1000.csv, split 800 latih / 200 validasi, 100 epoch.
import numpy as np, matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt

d = np.loadtxt("data/kelulusan_mahasiswa_1000.csv", delimiter=",", skiprows=1)
rng = np.random.default_rng(42)
idx = rng.permutation(len(d)); d = d[idx]
Xtr, ytr, Xva, yva = d[:800, :2], d[:800, 2], d[800:, :2], d[800:, 2]
EPOCHS = 100
LRS = [0.001, 0.01, 0.05, 0.1, 0.2]
w0 = rng.normal(0, 0.1, 2); b0 = 0.0

# (fungsi, turunan, target dipakai). Tanh memakai target -1/+1.
act = {
 "STEP":    (lambda z: (z >= 0).astype(float), None),
 "SIGMOID": (lambda z: 1/(1+np.exp(-z)), lambda z, a: a*(1-a)),
 "TANH":    (np.tanh, lambda z, a: 1-a**2),
 "RELU":    (lambda z: np.maximum(0, z), lambda z, a: (z > 0).astype(float)),
 "ELU":     (lambda z: np.where(z > 0, z, np.exp(np.minimum(z, 0))-1), lambda z, a: np.where(z > 0, 1.0, a+1)),
}

def run(name, lr):
    f, df = act[name]
    t_tr = 2*ytr-1 if name == "TANH" else ytr
    t_va = 2*yva-1 if name == "TANH" else yva
    w, b, hist = w0.copy(), b0, []
    for _ in range(EPOCHS):
        if name == "STEP":              # aturan perceptron, per data (online)
            for x, t in zip(Xtr, ytr):
                e = t - f(np.array([w @ x + b]))[0]
                if e != 0: w = w + lr*e*x; b += lr*e
        else:                            # gradient descent seluruh data (batch) pada MSE
            z = Xtr @ w + b; a = f(z)
            g = (a - t_tr) * df(z, a) * 2 / len(Xtr)
            w = w - lr*(Xtr.T @ g); b -= lr*g.sum()
        hist.append(np.mean((f(Xva @ w + b) - t_va)**2))
    return hist

fig, axs = plt.subplots(1, 5, figsize=(22, 4.2))
cols = plt.cm.viridis(np.linspace(0, 0.9, len(LRS)))
for ax, name in zip(axs, act):
    for lr, c in zip(LRS, cols):
        ax.plot(range(1, EPOCHS+1), run(name, lr), color=c, label=f"LR {lr}")
    ax.set_title(name); ax.set_xlabel("Epoch"); ax.grid(alpha=.3)
axs[0].set_ylabel("MSE validasi")
axs[-1].legend(title="Learning rate", loc="upper left", bbox_to_anchor=(1.01, 1))
fig.suptitle("Single Perceptron: MSE validasi per activation function")
fig.tight_layout()
fig.savefig("output/mse_validasi_per_aktivasi.png", dpi=130)
for n in act: print(n, [round(run(n, lr)[-1], 4) for lr in LRS])
