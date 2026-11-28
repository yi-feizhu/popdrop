(function () {
  "use strict";

  const CART_KEY = "popdrop_cart";
  const CHECKOUT_KEY = "popdrop_checkout";

  const SEED_ITEMS = [
    {
      skuId: "5001-YH-STD",
      productId: 2001,
      name: "奶油熊 · 黄帽兜限定款",
      spec: "黄帽兜 / 标准 21cm",
      price: 399,
      image: "../../popdrop-web/public/assets/product-01.jpg",
      quantity: 1,
      selected: true
    },
    {
      skuId: "5003-WA-STD",
      productId: 2003,
      name: "云朵精灵 · 晚安款",
      spec: "晚安款 / 标准 21cm",
      price: 289,
      image: "../../popdrop-web/public/assets/product-03.jpg",
      quantity: 1,
      selected: true
    },
    {
      skuId: "5006-01",
      productId: 2006,
      name: "迷你萌粒盲盒",
      spec: "随机款 / 迷你 6cm",
      price: 59,
      image: "../../popdrop-web/public/assets/product-05.jpg",
      quantity: 1,
      selected: false
    }
  ];

  function clone(items) {
    return JSON.parse(JSON.stringify(items));
  }

  function read() {
    try {
      const raw = localStorage.getItem(CART_KEY);
      if (raw === null) {
        localStorage.setItem(CART_KEY, JSON.stringify(SEED_ITEMS));
        return clone(SEED_ITEMS);
      }
      const items = JSON.parse(raw);
      return Array.isArray(items) ? items : [];
    } catch (error) {
      console.warn("[PopDropCart] 读取购物车失败", error);
      return [];
    }
  }

  function write(items) {
    localStorage.setItem(CART_KEY, JSON.stringify(items));
    updateBadges();
    window.dispatchEvent(new CustomEvent("popdrop:cart-change", { detail: clone(items) }));
  }

  function getItems() {
    return read();
  }

  function add(item) {
    const items = read();
    const quantity = Math.max(1, Number(item.quantity) || 1);
    const existing = items.find((it) => String(it.skuId) === String(item.skuId));
    if (existing) {
      existing.quantity = Math.min(99, existing.quantity + quantity);
      existing.selected = true;
      existing.price = Number(item.price) || existing.price;
      existing.spec = item.spec || existing.spec;
    } else {
      items.push({
        skuId: String(item.skuId),
        productId: item.productId || 0,
        name: item.name || "潮玩商品",
        spec: item.spec || "默认规格",
        price: Number(item.price) || 0,
        image: item.image || "../../popdrop-web/public/assets/product-01.jpg",
        quantity,
        selected: true
      });
    }
    write(items);
    return items;
  }

  function remove(skuId) {
    const items = read().filter((it) => String(it.skuId) !== String(skuId));
    write(items);
    return items;
  }

  function updateQuantity(skuId, quantity) {
    const items = read();
    const item = items.find((it) => String(it.skuId) === String(skuId));
    if (item) {
      item.quantity = Math.max(1, Math.min(99, Number(quantity) || 1));
      write(items);
    }
    return items;
  }

  function toggleSelect(skuId, selected) {
    const items = read();
    const item = items.find((it) => String(it.skuId) === String(skuId));
    if (item) {
      item.selected = Boolean(selected);
      write(items);
    }
    return items;
  }

  function toggleAll(selected) {
    const items = read();
    items.forEach((item) => {
      item.selected = Boolean(selected);
    });
    write(items);
    return items;
  }

  function getTotal() {
    return read()
      .filter((item) => item.selected)
      .reduce((sum, item) => sum + Number(item.price) * Number(item.quantity), 0);
  }

  function getCount() {
    return read().reduce((sum, item) => sum + Number(item.quantity), 0);
  }

  function getSelectedCount() {
    return read()
      .filter((item) => item.selected)
      .reduce((sum, item) => sum + Number(item.quantity), 0);
  }

  function getSelectedItems() {
    return read().filter((item) => item.selected);
  }

  function setCheckout(items) {
    localStorage.setItem(CHECKOUT_KEY, JSON.stringify(items));
  }

  function getCheckout() {
    try {
      const raw = localStorage.getItem(CHECKOUT_KEY);
      if (!raw) return [];
      const items = JSON.parse(raw);
      return Array.isArray(items) ? items : [];
    } catch (error) {
      console.warn("[PopDropCart] 读取结算商品失败", error);
      return [];
    }
  }

  function formatPrice(value) {
    const number = Number(value) || 0;
    return "¥" + (Math.round(number * 100) / 100).toFixed(2).replace(/\.00$/, "");
  }

  function updateBadges() {
    const count = getCount();
    document.querySelectorAll("[data-cart-count]").forEach((el) => {
      el.textContent = count > 99 ? "99+" : String(count);
      el.hidden = count === 0;
    });
  }

  function ensureToast() {
    let toast = document.getElementById("cartToast");
    if (!toast) {
      toast = document.createElement("div");
      toast.id = "cartToast";
      toast.className = "cart-toast";
      document.body.appendChild(toast);
    }
    return toast;
  }

  function toast(message) {
    const el = ensureToast();
    el.textContent = message;
    el.classList.add("is-show");
    clearTimeout(el._timer);
    el._timer = setTimeout(() => el.classList.remove("is-show"), 1600);
  }

  function bindAddButtons() {
    document.querySelectorAll("[data-add-to-cart]").forEach((el) => {
      if (el.dataset.cartBound === "1") return;
      el.dataset.cartBound = "1";
      el.setAttribute("role", "button");
      el.setAttribute("tabindex", "0");

      const handle = (event) => {
        event.preventDefault();
        event.stopPropagation();
        const data = el.dataset;
        add({
          skuId: data.skuId || data.productId || "default",
          productId: Number(data.productId) || 0,
          name: data.name || "潮玩商品",
          spec: data.spec || "默认规格",
          price: Number(data.price) || 0,
          image: data.image || "../../popdrop-web/public/assets/product-01.jpg",
          quantity: Number(data.quantity) || 1
        });
        toast("已加入购物车");
        updateBadges();
      };

      el.addEventListener("click", handle);
      el.addEventListener("keydown", (event) => {
        if (event.key === "Enter" || event.key === " ") {
          handle(event);
        }
      });
    });
  }

  window.PopDropCart = {
    add,
    remove,
    updateQuantity,
    toggleSelect,
    toggleAll,
    getItems,
    getSelectedItems,
    getTotal,
    getCount,
    getSelectedCount,
    setCheckout,
    getCheckout,
    formatPrice,
    updateBadges,
    toast
  };

  function init() {
    read();
    updateBadges();
    bindAddButtons();
    window.addEventListener("storage", (event) => {
      if (event.key === CART_KEY) updateBadges();
    });
  }

  if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", init);
  } else {
    init();
  }
})();
