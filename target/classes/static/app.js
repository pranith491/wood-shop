const $ = (id) => document.getElementById(id);
let authMode = "register";
let selected = {name:"",price:0};
const today = new Date().toISOString().slice(0,10);
$("bookingDate").min = today;
function showToast(message){const t=$("toast");t.textContent=message;t.style.display="block";setTimeout(()=>t.style.display="none",3200)}
function openModal(id){$(id).classList.remove("hidden")}
function closeModal(id){$(id).classList.add("hidden")}
document.querySelectorAll("[data-close]").forEach(b=>b.addEventListener("click",()=>closeModal(b.dataset.close)));
$("menuToggle").addEventListener("click",()=>$("nav").classList.toggle("open"));
document.querySelectorAll("#nav a").forEach(a=>a.addEventListener("click",()=>$("nav").classList.remove("open")));
function setMode(mode){authMode=mode;const reg=mode==="register";$("authTitle").textContent=reg?"Create account":"Login";$("nameLabel").classList.toggle("hidden",!reg);$("fullName").required=reg;$("authSubmit").textContent=reg?"Create account":"Login";$("registerTab").classList.toggle("active",reg);$("loginTab").classList.toggle("active",!reg);$("authPassword").autocomplete=reg?"new-password":"current-password";$("authMessage").textContent=""}
$("registerTab").onclick=()=>setMode("register");$("loginTab").onclick=()=>setMode("login");
$("loginOpen").onclick=()=>{setMode("login");openModal("authModal")};
async function api(url, options={}) {
 const response=await fetch(url,{...options,credentials:"same-origin",headers:{"Content-Type":"application/json",...(options.headers||{})}});
 const raw=await response.text();let data={};
 try{data=raw?JSON.parse(raw):{success:response.ok,message:response.ok?"Request completed.":"Server returned an empty response."}}catch{throw new Error("Server returned an invalid response. Please check the Spring Boot server logs.");}
 if(!response.ok||data.success===false)throw new Error(data.message||`Request failed (HTTP ${response.status}).`);
 return data;
}
$("authForm").addEventListener("submit",async e=>{e.preventDefault();$("authMessage").textContent="Please wait...";
 const payload={email:$("authEmail").value.trim(),password:$("authPassword").value};
 if(authMode==="register")payload.fullName=$("fullName").value.trim();
 try{const data=await api(`/api/auth/${authMode}`,{method:"POST",body:JSON.stringify(payload)});$("authMessage").textContent=data.message;closeModal("authModal");showToast(data.message);$("authForm").reset();}
 catch(err){$("authMessage").textContent=err.message;}
});
$("logoutBtn").onclick=async()=>{try{const d=await api("/api/auth/logout",{method:"POST",body:"{}"});showToast(d.message)}catch(e){showToast(e.message)}};
document.querySelectorAll(".book-btn").forEach(btn=>btn.addEventListener("click",async()=>{
 selected={name:btn.dataset.name,price:Number(btn.dataset.price)};
 try{await api("/api/auth/me");$("selectedProduct").textContent=`${selected.name} — ₹${selected.price.toLocaleString("en-IN")}`;$("bookingMessage").textContent="";openModal("bookingModal");}
 catch(e){setMode("login");openModal("authModal");$("authMessage").textContent="Please login or create an account before booking.";}
}));
$("bookingForm").addEventListener("submit",async e=>{e.preventDefault();$("bookingMessage").textContent="Submitting booking...";
 const payload={productName:selected.name,price:selected.price,customerName:$("customerName").value.trim(),email:$("customerEmail").value.trim(),phone:$("customerPhone").value.trim(),bookingDate:$("bookingDate").value};
 try{const d=await api("/api/bookings",{method:"POST",body:JSON.stringify(payload)});$("bookingMessage").textContent=`${d.message} Booking ID: ${d.bookingId}`;showToast(d.message);$("bookingForm").reset();}
 catch(err){$("bookingMessage").textContent=err.message;}
});
