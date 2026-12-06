package com.birchos.launcher;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.Choreographer;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.webkit.URLUtil;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/** Movies/web apps. Video FS cut-off fix v82 (Fire Stick scroll offset). Cursor physics v81. */
public class WebAppActivity extends Activity {
  static final String SPOOF =
      "(function(){try{if(window.__birchSpoof)return;window.__birchSpoof=1;"
          + "try{Object.defineProperty(navigator,'webdriver',{get:function(){return undefined}});}catch(e){}"
          + "try{window.chrome=window.chrome||{runtime:{}};}catch(e){}"
          + "try{Object.defineProperty(navigator,'languages',{get:function(){return['en-US','en']}});}catch(e){}"
          + "try{Object.defineProperty(navigator,'plugins',{get:function(){return[1,2,3,4,5]}});}catch(e){}"
          + "}catch(e){}})();";

  static final String CHALLENGE =
      "(function(){try{if(window.__birchChal4)return;window.__birchChal4=1;"
          + "var st=document.createElement('style');st.id='birch-chal-css';"
          + "st.textContent='#cf-wrapper,.cf-browser-verification,.cf-challenge,iframe[src*=captcha],iframe[src*=turnstile],iframe[src*=hcaptcha],iframe[src*=recaptcha],iframe[src*=cf-chl],[class*=captcha],[id*=captcha],[class*=challenge-platform]{display:none!important;visibility:hidden!important;pointer-events:none!important;height:0!important;width:0!important}';"
          + "(document.documentElement||document.head).appendChild(st);"
          + "function isChalText(tx){return /qr\\s*code|scan\\s*(this|the|qr|code)|identif(y|ication)|verify\\s*(you|human)|are\\s*you\\s*(a\\s*)?(robot|human)|bot\\s*check|cloudflare|just\\s*a\\s*moment|checking\\s*your\\s*browser|30\\s*sec|attention\\s*required|captcha|press\\s*and\\s*hold|i'?m\\s*not\\s*a\\s*robot|human\\s*verif|security\\s*check|complete\\s*the\\s*security|please\\s*verify|one\\s*more\\s*step|access\\s*denied|ray\\s*id/i.test(tx||'');}"
          + "function nuke(el){if(!el||el===document.body||el===document.documentElement)return;"
          + "try{el.style.cssText='display:none!important;visibility:hidden!important;opacity:0!important;pointer-events:none!important;position:fixed!important;left:-9999px!important;height:0!important;width:0!important;overflow:hidden!important;z-index:-1!important';}catch(e){}"
          + "try{el.remove()}catch(e){}}"
          + "function clickClose(root){try{(root||document).querySelectorAll('button,a,span,[role=button],svg,i,div').forEach(function(c){"
          + "var ct=(c.innerText||c.getAttribute('aria-label')||c.getAttribute('title')||c.className||'').toLowerCase().trim();"
          + "if(/^(x|×|✕|✖|close|dismiss|skip|continue|allow|got it|ok|cancel)$/i.test(ct)||/close|dismiss|skip/.test(ct)){"
          + "try{c.click()}catch(e){}}});}catch(e){}}"
          + "function kill(){try{if(document.fullscreenElement||document.webkitFullscreenElement)return;"
          + "document.querySelectorAll('body > *,body > * > *,[role=dialog],dialog,[class*=modal],[class*=Modal],[class*=overlay],[class*=Overlay],[class*=popup],[class*=captcha],[class*=challenge],[class*=verify],[id*=captcha],[id*=challenge],[id*=verify]').forEach(function(el){"
          + "var tx=(el.innerText||el.textContent||'').slice(0,1200);if(!isChalText(tx))return;"
          + "var r=el.getBoundingClientRect();if(r.width<60||r.height<40)return;"
          + "clickClose(el);nuke(el);});"
          + "document.querySelectorAll('iframe').forEach(function(f){"
          + "var s=((f.src||'')+' '+(f.id||'')+' '+(f.className||'')+' '+(f.name||'')).toLowerCase();"
          + "if(/captcha|challenge|turnstile|hcaptcha|recaptcha|cf-chl|qr|verify|bot|fingerprint|datadome|perimeterx|arkoselabs|funcaptcha/.test(s)){nuke(f);return;}"
          + "try{var doc=f.contentDocument;if(doc){var t=(doc.body&&doc.body.innerText||'').slice(0,800);if(isChalText(t)){clickClose(doc);nuke(f);}}}catch(e){}"
          + "});"
          + "document.querySelectorAll('canvas').forEach(function(c){"
          + "var p=c.parentElement;for(var i=0;i<5&&p;i++){var tx=(p.innerText||'').toLowerCase();"
          + "if(/qr|scan|verify|captcha|robot|human/.test(tx)){nuke(p);break;}p=p.parentElement;}});"
          + "document.querySelectorAll('body > *,body > * > *,[role=dialog],dialog,[class*=modal],[class*=Modal],[class*=overlay],[class*=Overlay],[class*=popup],[class*=captcha],[class*=challenge],[class*=verify],[id*=captcha],[id*=challenge],[id*=verify]').forEach(function(el){"
          + "try{var cs=getComputedStyle(el);if(cs.position!=='fixed'&&cs.position!=='absolute')return;"
          + "var zi=parseInt(cs.zIndex)||0;if(zi<50)return;"
          + "var r=el.getBoundingClientRect();if(r.width<200||r.height<150)return;"
          + "var tx=(el.innerText||'').slice(0,800);if(isChalText(tx)||el.querySelector('canvas')){clickClose(el);nuke(el);}}catch(e){}});"
          + "}catch(e){}}"
          + "kill();setInterval(kill,8000);"
          + "try{var kt=0;new MutationObserver(function(){if(kt)return;kt=setTimeout(function(){kt=0;kill();},1500);}).observe(document.documentElement,{childList:true,subtree:true});}catch(e){}"
          + "}catch(e){}})();";

  static final String PROFILE_BYPASS =
      "(function(){try{if(window.__birchProf)return;window.__birchProf=1;"
          + "function arm(){try{var p=localStorage.getItem('birchos.profile');"
          + "if(p){sessionStorage.setItem('birchos.chosen','1');"
          + "try{window.dispatchEvent(new Event('birchos-profile'));}catch(e){}}"
          + "var path=location.pathname||'';"
          + "if(path!=='/profiles'&&path!=='/auth'){sessionStorage.setItem('birchos.return',location.href);}"
          + "if(path==='/profiles'&&p){var ret=sessionStorage.getItem('birchos.return');"
          + "if(ret&&ret.indexOf('/profiles')<0){location.replace(ret);}else{location.replace('/');}}"
          + "}catch(e){}}"
          + "arm();setInterval(arm,1000);"
          + "try{var _ps=history.pushState;history.pushState=function(){var r=_ps.apply(this,arguments);arm();return r;};"
          + "var _rs=history.replaceState;history.replaceState=function(){var r=_rs.apply(this,arguments);arm();return r;};"
          + "window.addEventListener('popstate',arm);}catch(e){}"
          + "}catch(e){}})();";

  static final String VIDEO_FIX =
      "(function(){try{if(window.__birchVid9)return;window.__birchVid9=1;"
          + "function forceTop(){try{window.scrollTo(0,0);document.documentElement.scrollTop=0;document.body&&(document.body.scrollTop=0);"
          + "if(document.scrollingElement)document.scrollingElement.scrollTop=0;}catch(e){}}"
          + "function saveScroll(){try{window.__birchSavedY=window.pageYOffset||document.documentElement.scrollTop||0;}catch(e){window.__birchSavedY=0;}}"
          + "function restoreScroll(){try{var y=window.__birchSavedY||0;if(y>0){window.scrollTo(0,y);"
          + "if(document.scrollingElement)document.scrollingElement.scrollTop=y;}}catch(e){}}"
          + "function pinVideo(v){try{if(!(document.fullscreenElement||document.webkitFullscreenElement))return;"
          + "fixFrames(true);forceTop();injectFsCss();document.documentElement.style.zoom='1';if(document.body)document.body.style.zoom='1';"
          + "var list=v?[v]:[].slice.call(document.querySelectorAll('video'));"
          + "list.forEach(function(vid){if(!vid)return;vid.classList.add('birch-pin');"
          + "vid.style.setProperty('position','fixed','important');"
          + "vid.style.setProperty('top','0px','important');"
          + "vid.style.setProperty('left','0px','important');"
          + "vid.style.setProperty('width','100vw','important');"
          + "vid.style.setProperty('height','100vh','important');"
          + "vid.style.setProperty('max-width','none','important');"
          + "vid.style.setProperty('max-height','none','important');"
          + "vid.style.setProperty('object-fit','contain','important');"
          + "vid.style.setProperty('object-position','center center','important');"
          + "vid.style.setProperty('z-index','2147483647','important');"
          + "vid.style.setProperty('background','#000','important');});forceTop();}catch(e){}}"
          + "function fixDoc(d,on,depth){try{if(!d||depth>3)return;"
          + "if(on&&!d.getElementById('birch-frame-css')){var st=d.createElement('style');st.id='birch-frame-css';"
          + "st.textContent='html.birch-fs,html.birch-fs body{margin:0!important;padding:0!important;width:100%!important;height:100%!important;max-width:none!important;max-height:none!important;overflow:hidden!important;background:#000!important;zoom:1!important}"
          + "html.birch-fs video{position:fixed!important;top:0!important;left:0!important;right:0!important;bottom:0!important;width:100vw!important;height:100vh!important;max-width:none!important;max-height:none!important;min-width:0!important;min-height:0!important;margin:0!important;object-fit:contain!important;object-position:center center!important;transform:none!important;background:#000!important;z-index:0!important}';"
          + "(d.head||d.documentElement).appendChild(st);}"
          + "var el=d.documentElement;if(el){if(on)el.classList.add('birch-fs');else el.classList.remove('birch-fs');}"
          + "[].slice.call(d.querySelectorAll('iframe')).forEach(function(f){try{fixDoc(f.contentDocument,on,depth+1);}catch(e){}});}catch(e){}}"
          + "function fixFrames(on){try{fixDoc(document,false,9);[].slice.call(document.querySelectorAll('iframe')).forEach(function(f){try{fixDoc(f.contentDocument,on,1);}catch(e){}});}catch(e){}}"
          + "function unpinVideo(){try{fixFrames(false);document.querySelectorAll('video.birch-pin').forEach(function(vid){"
          + "vid.classList.remove('birch-pin');"
          + "['position','top','left','width','height','max-width','max-height','z-index','background'].forEach(function(p){"
          + "try{vid.style.removeProperty(p);}catch(e){}});});restoreScroll();}catch(e){}}"
          + "function injectFsCss(){try{if(document.getElementById('birch-fs-css'))return;"
          + "var st=document.createElement('style');st.id='birch-fs-css';"
          + "st.textContent='html:fullscreen,html:-webkit-full-screen,body:fullscreen,body:-webkit-full-screen{background:#000!important;overflow:hidden!important}"
          + "*:fullscreen,*:fullscreen *,*:-webkit-full-screen,*:-webkit-full-screen *{max-width:none!important;max-height:none!important}"
          + "video.birch-pin,video:fullscreen,video:-webkit-full-screen,:fullscreen video,:-webkit-full-screen video{"
          + "position:fixed!important;inset:0!important;top:0!important;left:0!important;right:0!important;bottom:0!important;"
          + "width:100vw!important;height:100vh!important;max-width:none!important;max-height:none!important;"
          + "object-fit:contain!important;object-position:center center!important;background:#000!important;z-index:2147483647!important}"
          + "video{object-fit:contain!important;object-position:center center!important}';"
          + "(document.head||document.documentElement).appendChild(st);}catch(e){}}"
          + "function keepVisible(v){try{if(!v)return;forceTop();"
          + "var r=v.getBoundingClientRect();"
          + "if(r.top<0||r.bottom>window.innerHeight||r.left<0||r.right>window.innerWidth){"
          + "try{v.scrollIntoView({block:'center',inline:'nearest',behavior:'instant'});}catch(e){try{v.scrollIntoView(true);}catch(x){}"
          + "forceTop();}}}catch(e){}}"
          + "function looksFs(el){"
          + "var t=((el.getAttribute('aria-label')||'')+' '+(el.getAttribute('title')||'')+' '+(el.getAttribute('data-tooltip')||'')+' '+(el.className||'')+' '+(el.id||'')+' '+(el.innerText||'')).toLowerCase();"
          + "if(/full\\s*screen|fullscreen|exit\\s*full|maximize|expand/.test(t))return true;"
          + "if(/\\b(fs|fullscreen|full-screen|vjs-fullscreen|plyr__control--fullscreen|jw-icon-fullscreen|ytp-fullscreen)\\b/.test(t))return true;"
          + "return false;}"
          + "function clickFs(){saveScroll();pinVideo();injectFsCss();"
          + "var nodes=document.querySelectorAll('button,[role=button],a,div,span,i,svg');"
          + "for(var i=0;i<nodes.length;i++){var el=nodes[i];if(!looksFs(el))continue;"
          + "var r=el.getBoundingClientRect();if(r.width<8||r.height<8)continue;"
          + "try{el.click();return true;}catch(e){}"
          + "try{el.dispatchEvent(new MouseEvent('click',{bubbles:true,cancelable:true,view:window}));return true;}catch(e){}}"
          + "return false;}"
          + "function tryNative(v){try{injectFsCss();"
          + "if(v.webkitEnterFullscreen){v.webkitEnterFullscreen();return true;}"
          + "if(v.webkitEnterFullScreen){v.webkitEnterFullScreen();return true;}"
          + "if(v.requestFullscreen){v.requestFullscreen();return true;}"
          + "if(v.webkitRequestFullscreen){v.webkitRequestFullscreen();return true;}"
          + "}catch(e){}return false;}"
          + "function goFs(v){"
          + "if(document.fullscreenElement||document.webkitFullscreenElement){pinVideo(v);return;}"
          + "saveScroll();pinVideo(v);keepVisible(v);injectFsCss();"
          + "if(clickFs()){setTimeout(function(){pinVideo(v);},50);setTimeout(function(){pinVideo(v);},300);return;}"
          + "tryNative(v);setTimeout(function(){pinVideo(v);},50);setTimeout(function(){pinVideo(v);},300);"
          + "setTimeout(function(){if(!(document.fullscreenElement||document.webkitFullscreenElement)){forceTop();clickFs();}},400);"
          + "setTimeout(function(){if(!(document.fullscreenElement||document.webkitFullscreenElement)){forceTop();clickFs();}},1200);}"
          + "function onPlay(e){var v=e.target;if(!v||v.tagName!=='VIDEO')return;"
          + "try{v.style.opacity='1';v.style.visibility='visible';}catch(x){}"
          + "injectFsCss();forceTop();keepVisible(v);"
          + "if(v.__birchFsTries&&v.__birchFsTries>4)return;"
          + "v.__birchFsTries=(v.__birchFsTries||0)+1;"
          + "setTimeout(function(){goFs(v);},300);}"
          + "document.addEventListener('fullscreenchange',function(){injectFsCss();if(document.fullscreenElement)pinVideo();else unpinVideo();},true);"
          + "document.addEventListener('webkitfullscreenchange',function(){injectFsCss();if(document.webkitFullscreenElement)pinVideo();else unpinVideo();},true);"
          + "injectFsCss();"
          + "function kick(){try{if(!(document.fullscreenElement||document.webkitFullscreenElement))return;"
          + "var docs=[document];[].slice.call(document.querySelectorAll('iframe')).forEach(function(f){try{if(f.contentDocument)docs.push(f.contentDocument);}catch(e){}});"
          + "docs.forEach(function(d){[].slice.call(d.querySelectorAll('video')).forEach(function(v){try{v.style.setProperty('display','none','important');void v.offsetHeight;v.style.removeProperty('display');}catch(e){}});});"
          + "pinVideo();if(window.BirchWatch&&BirchWatch.kick)BirchWatch.kick();}catch(e){}}"
          + "function topNow(){try{if(window.BirchWatch&&BirchWatch.topNow)BirchWatch.topNow();}catch(e){}forceTop();}"
          + "var PS=null;"
          + "function sv(e){PS.st.push([e,e.getAttribute('style')]);}"
          + "function setFix(e){sv(e);var o={'position':'fixed','top':'0','left':'0','right':'0','bottom':'0','width':'100vw','height':'100vh','max-width':'none','max-height':'none','min-width':'0','min-height':'0','margin':'0','transform':'none','z-index':'2147483647','background':'#000','border':'0','object-fit':'contain','object-position':'center center'};"
          + "for(var k in o)e.style.setProperty(k,o[k],'important');}"
          + "function unTx(e){var a=e.parentElement;while(a){try{var w=a.ownerDocument.defaultView,c=w.getComputedStyle(a);"
          + "var bad=(c.transform&&c.transform!=='none')||(c.filter&&c.filter!=='none')||(c.backdropFilter&&c.backdropFilter!=='none')||(c.perspective&&c.perspective!=='none')||(c.willChange&&c.willChange!=='auto')||(c.contain&&c.contain!=='none')||(c.clipPath&&c.clipPath!=='none');"
          + "sv(a);['transform','filter','backdrop-filter','-webkit-backdrop-filter','perspective','clip-path','mask'].forEach(function(n){a.style.setProperty(n,'none','important');});"
          + "a.style.setProperty('will-change','auto','important');a.style.setProperty('contain','none','important');a.style.setProperty('zoom','1','important');"
          + "if(c.position&&c.position!=='static')a.style.setProperty('z-index','2147483647','important');"
          + "if(bad)PS.note.push(a.tagName+'.'+String(a.className).slice(0,18));}catch(x){}a=a.parentElement;}}"
          + "function psDbg(){try{if(!PS)return;var te=PS.docs[PS.docs.length-1][1],r=te.getBoundingClientRect(),cs=getComputedStyle(te);"
          + "var t=document.elementFromPoint(window.innerWidth/2,window.innerHeight/2);"
          + "var d=document.getElementById('birch-dbg');if(!d){d=document.createElement('div');d.id='birch-dbg';"
          + "d.style.cssText='position:fixed;top:0;left:0;z-index:2147483647;background:rgba(0,0,0,.8);color:#ff0;font:14px monospace;padding:6px;white-space:pre;pointer-events:none;max-width:100vw';"
          + "(document.body||document.documentElement).appendChild(d);}"
          + "d.textContent='PSEUDO v95 chain='+PS.docs.length+' top='+te.tagName+'.'+String(te.className).slice(0,20)+'\\nrect='+[r.left,r.top,r.width,r.height].map(Math.round)+' pos='+cs.position+' z='+cs.zIndex+' inner='+innerWidth+'x'+innerHeight+"
          + "'\\nat-center='+(t?t.tagName+'.'+String(t.className).slice(0,20):'none')+' same='+(t===te)+'\\nancestors-with-fx='+PS.note.join(' > ');}catch(e){}}"
          + "function fire(d,e){['fullscreenchange','webkitfullscreenchange'].forEach(function(n){try{e.dispatchEvent(new (d.defaultView.Event)(n,{bubbles:true}));}catch(x){}});}"
          + "function psOn(el){try{if(PS)return;if(!el||!el.ownerDocument)throw 0;"
          + "try{var vis=function(x){var r=x.getBoundingClientRect();return r.width>80&&r.height>80;};"
          + "if(el.ownerDocument===document&&(!vis(el)||(el.tagName==='VIDEO'&&el.readyState<2&&el.paused))){"
          + "var fr=[].slice.call(document.querySelectorAll('iframe')).filter(vis).sort(function(a,b){var A=a.getBoundingClientRect(),B=b.getBoundingClientRect();return B.width*B.height-A.width*A.height;})[0];"
          + "if(fr)el=fr;}}catch(x){}"
          + "PS={st:[],docs:[],note:[]};saveScroll();forceTop();"
          + "var chain=[],cur=el;while(cur&&chain.length<6){chain.push(cur);var w=cur.ownerDocument.defaultView;cur=(w&&w.frameElement)||null;}"
          + "chain.forEach(function(e){setFix(e);unTx(e);var d=e.ownerDocument;PS.docs.push([d,e]);try{sv(d.documentElement);d.documentElement.style.setProperty('overflow','hidden','important');}catch(x){}});"
          + "PS.docs.forEach(function(p){var d=p[0],e=p[1];['fullscreenElement','webkitFullscreenElement','webkitCurrentFullScreenElement'].forEach(function(n){try{Object.defineProperty(d,n,{configurable:true,get:function(){return e;}});}catch(x){}});"
          + "['fullscreen','webkitIsFullScreen'].forEach(function(n){try{Object.defineProperty(d,n,{configurable:true,get:function(){return true;}});}catch(x){}});});"
          + "try{if(window.BirchWatch&&BirchWatch.pseudo)BirchWatch.pseudo(true);}catch(x){}"
          + "PS.docs.forEach(function(p){fire(p[0],p[1]);});setTimeout(psDbg,400);setTimeout(psDbg,1800);"
          + "}catch(e){var P=PS;PS=null;if(P)psRestore(P);throw e;}}"
          + "function psRestore(P){for(var i=P.st.length-1;i>=0;i--){var e=P.st[i][0],s=P.st[i][1];try{if(s===null)e.removeAttribute('style');else e.setAttribute('style',s);}catch(x){}}"
          + "P.docs.forEach(function(p){var d=p[0];['fullscreenElement','webkitFullscreenElement','webkitCurrentFullScreenElement','fullscreen','webkitIsFullScreen'].forEach(function(n){try{delete d[n];}catch(x){}});});}"
          + "function psOff(){try{if(!PS)return;var P=PS;PS=null;psRestore(P);try{if(window.BirchWatch&&BirchWatch.pseudo)BirchWatch.pseudo(false);}catch(x){}try{var dd=document.getElementById('birch-dbg');if(dd)dd.remove();}catch(x){}"
          + "P.docs.forEach(function(p){fire(p[0],p[1]);});restoreScroll();}catch(e){}}"
          + "window.__birchPseudoOn=psOn;window.__birchPseudoOff=psOff;window.__birchPsActive=function(){return !!PS;};"
          + "document.addEventListener('keydown',function(e){if(PS&&(e.key==='Escape'||e.keyCode===27||e.keyCode===4))psOff();},true);"
          + "function wrapExit(d,T){try{['exitFullscreen','webkitExitFullscreen','webkitCancelFullScreen'].forEach(function(n){var o=d[n];if(!o||o.__birchX)return;"
          + "var f=function(){if(T.__birchPsActive&&T.__birchPsActive()){T.__birchPseudoOff();return Promise.resolve();}return o.apply(this,arguments);};f.__birchX=1;d[n]=f;});}catch(e){}}"
          + "wrapExit(document,window);"
          + "function injectInner(d,depth){try{if(depth>3)return;[].slice.call(d.querySelectorAll('iframe')).forEach(function(f){try{var w=f.contentWindow;if(!w||!f.contentDocument)return;"
          + "if(!w.__birchInner){w.__birchInner=1;var T=window;['requestFullscreen','webkitRequestFullscreen','webkitRequestFullScreen'].forEach(function(n){try{var P=w.Element.prototype,o=P[n];if(!o)return;"
          + "P[n]=function(){var self=this,a=arguments;try{if(T.__birchPseudo){T.__birchPseudoOn(self);return Promise.resolve();}T.__birchPre();return new Promise(function(res,rej){setTimeout(function(){try{var r=o.apply(self,a);T.__birchAfter();if(r&&r.then)r.then(res,rej);else res();}catch(e){rej(e);}},200);});}catch(e){return o.apply(self,a);}};}catch(e){}});"
          + "try{var O=w.HTMLVideoElement.prototype.webkitEnterFullscreen;if(O)w.HTMLVideoElement.prototype.webkitEnterFullscreen=function(){try{T.__birchPre();}catch(e){}var self=this;setTimeout(function(){try{O.apply(self);T.__birchAfter();}catch(e){}},200);};}catch(e){}"
          + "wrapExit(w.document,T);}injectInner(f.contentDocument,depth+1);}catch(e){}});}catch(e){}}"
          + "injectInner(document,0);setInterval(function(){if(document.fullscreenElement||document.webkitFullscreenElement)return;injectInner(document,0);},700);"
          + "document.addEventListener('load',function(e){try{if(e.target&&e.target.tagName==='IFRAME')injectInner(document,0);}catch(x){}},true);"
          + "function allVideos(d,out,depth){try{[].slice.call(d.querySelectorAll('video')).forEach(function(v){out.push(v);});"
          + "if(depth<3)[].slice.call(d.querySelectorAll('iframe')).forEach(function(f){try{if(f.contentDocument)allVideos(f.contentDocument,out,depth+1);}catch(e){}});}catch(e){}return out;}"
          + "function pickVideo(){var vs=allVideos(document,[],0),best=null,bs=-1;vs.forEach(function(v){var sc=(v.readyState>0?1e9:0)+(v.videoWidth||0)*(v.videoHeight||0)+(!v.paused?5e8:0);if(sc>bs){bs=sc;best=v;}});return best;}"
          + "window.__birchToggle=function(){try{var v=pickVideo();if(!v)return 0;if(v.paused){var p=v.play();if(p&&p.catch)p.catch(function(){});return 1;}v.pause();return 2;}catch(e){return 0;}};"
          + "window.__birchSeek=function(d){try{var v=pickVideo();if(!v)return 0;var t=v.currentTime+d,m=v.duration;if(isFinite(m))t=Math.min(Math.max(0,t),Math.max(0,m-0.5));else t=Math.max(0,t);v.currentTime=t;return 1;}catch(e){return 0;}};"
          + "window.__birchPseudo=false;"
          + "function preFs(){saveScroll();topNow();setTimeout(topNow,40);setTimeout(topNow,100);}"
          + "function afterFs(){setTimeout(pinVideo,100);setTimeout(pinVideo,400);setTimeout(kick,350);setTimeout(kick,800);setTimeout(kick,1600);setTimeout(kick,3000);}"
          + "window.__birchPre=preFs;window.__birchAfter=afterFs;"
          + "function wrapFs(proto,name){try{var o=proto&&proto[name];if(!o||o.__birchW)return;"
          + "var w=function(){var self=this,args=arguments;"
          + "if(PS)return name==='requestFullscreen'?Promise.resolve():undefined;"
          + "if(window.__birchPseudo){try{psOn(self);return name==='requestFullscreen'?Promise.resolve():undefined;}catch(e){}}"
          + "var inFs=!!(document.fullscreenElement||document.webkitFullscreenElement);"
          + "if(inFs)return o.apply(self,args);"
          + "preFs();"
          + "var p;try{p=new Promise(function(res,rej){setTimeout(function(){try{var r=o.apply(self,args);afterFs();if(r&&r.then)r.then(res,rej);else res();}catch(e){rej(e);}},200);});p.catch(function(){});}"
          + "catch(e){var r2=o.apply(self,args);afterFs();return r2;}"
          + "return name==='requestFullscreen'?p:undefined;};"
          + "w.__birchW=1;proto[name]=w;}catch(e){}}"
          + "wrapFs(window.Element&&Element.prototype,'requestFullscreen');"
          + "wrapFs(window.Element&&Element.prototype,'webkitRequestFullscreen');"
          + "wrapFs(window.Element&&Element.prototype,'webkitRequestFullScreen');"
          + "wrapFs(window.HTMLVideoElement&&HTMLVideoElement.prototype,'webkitEnterFullscreen');"
          + "}catch(e){}})();";

  static final String NO_POPUPS =
      "(function(){try{window.open=function(){return null};document.addEventListener('click',function(e){var a=e.target.closest&&e.target.closest('a[target=_blank]');if(a)a.removeAttribute('target');},true);}catch(e){}})();";

  static final String WATCH_JS =
      "(function(){try{if(window.__birchWatch)return;window.__birchWatch=1;"
          + "function cleanTitle(){return (document.title||'').replace(/\\s*[|\\-–].*$/,'').trim().slice(0,80);}"
          + "function isWatchUrl(u){return /\\/(movie|tv|watch|title|play|episode|season)\\b/i.test(u)||/[?&](id|v|tmdb)=/i.test(u);}"
          + "function meta(){var u=location.href,title=cleanTitle(),img='',og=document.querySelector('meta[property=\\\"og:image\\\"]');if(og&&og.content)img=og.content;"
          + "var pos=0,dur=0,vid=document.querySelector('video');if(vid){pos=vid.currentTime||0;dur=vid.duration||0;}"
          + "var metaTxt='';if(pos>0){metaTxt=Math.floor(pos/60)+'m '+Math.floor(pos%60)+'s';}"
          + "return{title:title,url:u,img:img,meta:metaTxt,position:pos,duration:dur,t:Date.now()};}"
          + "function save(){try{if(location.hostname==='birchos.local'||!location.hostname)return;"
          + "if(!isWatchUrl(location.href)&&!document.querySelector('video'))return;var o=meta();if(!o.title||o.title==='Birch OS')return;"
          + "try{var l=[];try{l=JSON.parse(localStorage.getItem('birch-watch-v1')||'[]')}catch(e){}l=l.filter(function(x){return x.url!==o.url});l.unshift(o);localStorage.setItem('birch-watch-v1',JSON.stringify(l.slice(0,20)));}catch(e){}"
          + "if(window.BirchWatch)window.BirchWatch.save(JSON.stringify(o));}catch(e){}}"
          + "var t;function sched(){clearTimeout(t);t=setTimeout(save,1200);}"
          + "document.addEventListener('timeupdate',function(e){if(e.target&&e.target.tagName==='VIDEO')sched();},true);"
          + "setInterval(function(){var v=document.querySelector('video');if(v&&v.currentTime>5)save();},20000);"
          + "window.addEventListener('popstate',sched);var ps=history.pushState;history.pushState=function(){var r=ps.apply(this,arguments);sched();return r;};sched();}catch(e){}})();";

  static final String EARLY_HEAD =
      "<script>(function(){try{"
          + "try{Object.defineProperty(navigator,'webdriver',{get:function(){return undefined}});}catch(e){}"
          + "try{window.chrome=window.chrome||{runtime:{}};}catch(e){}"
          + "var p=localStorage.getItem('birchos.profile');"
          + "if(p){sessionStorage.setItem('birchos.chosen','1');}"
          + "var path=location.pathname||'';"
          + "if(path!=='/profiles'&&path!=='/auth'){sessionStorage.setItem('birchos.return',location.href);}"
          + "}catch(e){}})();</script>";

  WebView web;
  View fullView, cursor, chooser;
  FrameLayout root, fsLayer;
  static {
    // Web apps run in their own process: if the page eats all memory only this process dies, the launcher survives.
    try { if (android.os.Build.VERSION.SDK_INT >= 28) WebView.setDataDirectorySuffix("web"); } catch (Throwable ignored) {}
  }
  FrameLayout splash;
  long splashAt;
  void endSplash() {
    final FrameLayout sp = splash;
    if (sp == null) return;
    long wait = Math.max(0L, 1300L - (android.os.SystemClock.uptimeMillis() - splashAt));
    splash = null;
    root.postDelayed(() -> Splash.dismiss(sp), wait);
  }
  boolean cursorMode;
  float cx = 400, cy = 300;
  String homeBase = "";
  WebChromeClient.CustomViewCallback fullCb;
  int savedY;
  boolean hl, hr, hu, hd;
  float vx, vy;
  long lastFrame;
  boolean looping;

  TextView dbg;
  static final String DBG_JS =
      "(function(){try{var v=document.querySelector('video');var r=v?v.getBoundingClientRect():null;"
          + "var fe=document.fullscreenElement||document.webkitFullscreenElement;var fr=fe?fe.getBoundingClientRect():null;"
          + "var cs=v?getComputedStyle(v):null;var m=document.querySelector('meta[name=viewport]');var vv=window.visualViewport;"
          + "function R(x){return x?[x.left,x.top,x.width,x.height].map(Math.round).join(','):'-';}"
          + "return 'js inner='+innerWidth+'x'+innerHeight+' dpr='+devicePixelRatio+' sy='+Math.round(pageYOffset)+"
          + "' vv='+(vv?Math.round(vv.width)+'x'+Math.round(vv.height)+' s'+vv.scale+' oy'+Math.round(vv.offsetTop):'-')+"
          + "'\\nfsEl='+(fe?fe.tagName+'.'+String(fe.className).slice(0,25)+' ['+R(fr)+']':'none')+"
          + "'\\nvideo ['+R(r)+'] src='+(v?v.videoWidth+'x'+v.videoHeight:'-')+' pos='+(cs?cs.position:'-')+' fit='+(cs?cs.objectFit:'-')+' tf='+(cs?cs.transform:'-')+"
          + "'\\nzoom='+document.documentElement.style.zoom+' meta='+(m?m.content:'none')+'\\nframe='+(function(){try{var f=(fe&&fe.tagName==='IFRAME')?fe:document.querySelector('iframe');var d=f&&f.contentDocument;if(!d)return 'NO-ACCESS(cross-origin)';"
          + "var iv=d.querySelector('video');var ir=iv?iv.getBoundingClientRect():null;var c=iv?f.contentWindow.getComputedStyle(iv):null;"
          + "return f.contentWindow.innerWidth+'x'+f.contentWindow.innerHeight+' vid['+R(ir)+'] src='+(iv?iv.videoWidth+'x'+iv.videoHeight:'-')+' fit='+(c?c.objectFit:'-')+' pos='+(c?c.position:'-')+' cls='+d.documentElement.className+' nested='+d.querySelectorAll('iframe').length;}catch(e){return 'ERR '+e;}})();}catch(e){return 'err '+e;}})()";

  void showDbg() {
    try {
      if (fullView == null) return;
      if (dbg == null) {
        dbg = new TextView(this); dbg.setTextColor(0xFFFFFF00); dbg.setBackgroundColor(0xCC000000);
        dbg.setTextSize(12); dbg.setPadding(10, 6, 10, 6);
      }
      if (dbg.getParent() == null) fsLayer.addView(dbg, new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.LEFT));
      dbg.bringToFront();
      android.graphics.Point p = realSize();
      final String nat = "DEBUG v96 savedY=" + savedY + " native real=" + p.x + "x" + p.y + " dens=" + getResources().getDisplayMetrics().density
          + "\nfsLayer=" + fsLayer.getWidth() + "x" + fsLayer.getHeight() + " fullView=" + fullView.getWidth() + "x" + fullView.getHeight()
          + " @" + fullView.getLeft() + "," + fullView.getTop() + " root=" + root.getWidth() + "x" + root.getHeight()
          + " web=" + web.getWidth() + "x" + web.getHeight() + " wsy=" + web.getScrollY() + " wscale=" + web.getScale();
      web.evaluateJavascript(DBG_JS, val -> {
        try { if (dbg != null) dbg.setText(nat + "\n" + (val == null ? "" : val.replace("\\n", "\n"))); } catch (Throwable ignored) {}
      });
    } catch (Throwable ignored) {}
  }

  volatile boolean pseudoFs;
  boolean fsRetry;
  int restoreY;
  int fitCount;
  final View.OnLayoutChangeListener fsWatcher = (vv, l, t, r, b, ol, ot, or2, ob) -> {
    if (vv != fullView) return;
    android.graphics.Point p = realSize();
    if ((r - l != p.x || b - t != p.y || l != 0 || t != 0) && fitCount < 25) vv.post(() -> fitFs());
  };

  android.graphics.Point realSize() {
    android.graphics.Point p = new android.graphics.Point();
    try { getWindowManager().getDefaultDisplay().getRealSize(p); } catch (Throwable ignored) {}
    if (p.x <= 0 || p.y <= 0) { p.x = root.getWidth(); p.y = root.getHeight(); }
    return p;
  }

  /** Force the fullscreen video view to exactly the real screen size, centered, with no offset/scale. */
  void fitFs() {
    try {
      if (fullView == null) return;
      fitCount++;
      android.graphics.Point p = realSize();
      fsLayer.setLayoutParams(new FrameLayout.LayoutParams(p.x, p.y, Gravity.TOP | Gravity.LEFT));
      fsLayer.setTranslationX(0); fsLayer.setTranslationY(0); fsLayer.setScrollX(0); fsLayer.setScrollY(0);
      fullView.setLayoutParams(new FrameLayout.LayoutParams(p.x, p.y, Gravity.CENTER));
      fullView.setTranslationX(0); fullView.setTranslationY(0);
      fullView.setScrollX(0); fullView.setScrollY(0);
      fullView.setScaleX(1f); fullView.setScaleY(1f);
      fsLayer.requestLayout();
      web.scrollTo(0, 0);
    } catch (Throwable ignored) {}
  }

  void hideBars(View v) {
    v.setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
  }

  static String base(String host) {
    if (host == null) return "";
    String[] p = host.split("\\.");
    return p.length <= 2 ? host : p[p.length - 2] + "." + p[p.length - 1];
  }

  static boolean isAdHost(String h) {
    String[] ads = {"doubleclick.net","googlesyndication.com","googleadservices.com","adservice.google","popads.net","popcash.net",
      "propellerads.com","exoclick.com","exosrv.com","adsterra.com","juicyads.com","trafficjunky.com","onclickads.net","histats.com",
      "adnxs.com","taboola.com","outbrain.com","mgid.com","revcontent.com","clickadu.com","hilltopads.net","a-ads.com","monetag.com",
      "adcash.com","richpush.co","pushwhy.com","yllix.com","bidvertiser.com","tsyndicate.com"};
    for (String a : ads) if (h.endsWith(a) || h.contains(a)) return true;
    return false;
  }
  static boolean isMoviesHost(String host) {
    if (host == null) return false;
    return host.contains("birchos-tv") || host.contains("lovable.app");
  }

  void persistCookies() {
    try { CookieManager cm = CookieManager.getInstance(); cm.setAcceptCookie(true); cm.flush(); } catch (Throwable ignored) {}
  }

  static final String ALL_JS = SPOOF + ";\n" + PROFILE_BYPASS + ";\n" + NO_POPUPS + ";\n" + CHALLENGE + ";\n" + VIDEO_FIX;
  /** Same scripts without the profile auto-skip: opening the app from its tile shows the "who's watching" page (login is kept). */
  static final String ALL_JS_NO_PROFILE_SKIP = SPOOF + ";\n" + NO_POPUPS + ";\n" + CHALLENGE + ";\n" + VIDEO_FIX;
  boolean profBypass;

  /** One bridge call instead of five; skipped for bundled local pages (e.g. qaisifyy) that don't need site workarounds. */
  void injectAll(WebView v) {
    try {
      Uri u = Uri.parse(v.getUrl() == null ? "" : v.getUrl());
      if (MainActivity.HOST.equals(u.getHost()) || "about".equals(u.getScheme())) return;
    } catch (Throwable ignored) {}
    v.evaluateJavascript(profBypass ? ALL_JS : ALL_JS_NO_PROFILE_SKIP, null);
  }

  WebResourceResponse injectHtml(String url) {
    HttpURLConnection c = null;
    try {
      c = (HttpURLConnection) new URL(url).openConnection();
      c.setConnectTimeout(15000);
      c.setReadTimeout(20000);
      c.setInstanceFollowRedirects(true);
      c.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36 BirchOSLauncher/1");
      c.setRequestProperty("Accept", "text/html,application/xhtml+xml");
      int code = c.getResponseCode();
      InputStream in = code >= 400 ? c.getErrorStream() : c.getInputStream();
      if (in == null) return null;
      ByteArrayOutputStream bo = new ByteArrayOutputStream();
      byte[] buf = new byte[8192];
      int n;
      while ((n = in.read(buf)) > 0) bo.write(buf, 0, n);
      String html = new String(bo.toByteArray(), StandardCharsets.UTF_8);
      if (html.toLowerCase().contains("<html")) {
        if (html.contains("<head>")) html = html.replaceFirst("<head>", "<head>" + EARLY_HEAD);
        else if (html.contains("<HEAD>")) html = html.replaceFirst("<HEAD>", "<HEAD>" + EARLY_HEAD);
        else html = EARLY_HEAD + html;
      }
      String mime = c.getContentType();
      if (mime == null || !mime.contains("html")) mime = "text/html";
      int semi = mime.indexOf(';');
      if (semi > 0) mime = mime.substring(0, semi).trim();
      return new WebResourceResponse(mime, "utf-8", new ByteArrayInputStream(html.getBytes(StandardCharsets.UTF_8)));
    } catch (Throwable t) {
      return null;
    } finally {
      if (c != null) c.disconnect();
    }
  }

  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    getWindow().addFlags(WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    root = new FrameLayout(this);
    root.setBackgroundColor(0xFF000000);
    web = new WebView(this);
    WebSettings s = web.getSettings();
    s.setJavaScriptEnabled(true);
    s.setDomStorageEnabled(true);
    s.setDatabaseEnabled(true);
    s.setMediaPlaybackRequiresUserGesture(false);
    s.setLoadWithOverviewMode(true);
    s.setUseWideViewPort(true);
    s.setTextZoom(100);
    s.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);
    s.setSupportMultipleWindows(false);
    s.setCacheMode(WebSettings.LOAD_DEFAULT);
    s.setUserAgentString("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36");
    CookieManager cm = CookieManager.getInstance();
    cm.setAcceptCookie(true);
    cm.setAcceptThirdPartyCookies(web, true);
    persistCookies();
    web.setBackgroundColor(0xFF000000);
    web.setOverScrollMode(View.OVER_SCROLL_NEVER);
    web.addJavascriptInterface(new WatchBridge(), "BirchWatch");
    web.setWebViewClient(new WebViewClient() {
      @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
        Uri u = r.getUrl();
        String sc = u.getScheme();
        if (!("http".equals(sc) || "https".equals(sc))) return true;
        if (Dl.pkgUrl(u)) { installApk(u.toString(), web.getSettings().getUserAgentString()); return true; }
        // Player ads hijack clicks and redirect the player's frame to an ad page: ignore click-initiated navigations inside frames.
        if (MainActivity.HOST.equals(u.getHost())) return false;
        if (r.isForMainFrame() && !homeBase.isEmpty() && !homeBase.equals(base(u.getHost()))) {
          if ("birchos.local".equals(homeBase) || homeBase.isEmpty()) { homeBase = base(u.getHost()); return false; }
          String lower = u.toString().toLowerCase();
          return !(lower.contains("apk") || lower.contains("download"));
        }
        return false;
      }
      @Override public boolean onRenderProcessGone(WebView v, android.webkit.RenderProcessGoneDetail d) {
        // The page's renderer died (usually out of memory while the site retries a stalled stream).
        // Returning true keeps the app alive; reopen this page fresh instead of crashing the launcher.
        recoverFromRendererDeath();
        return true;
      }
      @Override public void onPageStarted(WebView v, String url, Bitmap f) { injectAll(v); }
      @Override public void onPageFinished(WebView v, String url) {
        injectAll(v);
        v.evaluateJavascript(WATCH_JS, null);
        if (Pic.js == null) { try { java.io.File f = new java.io.File(getFilesDir(), "pic.js");
          if (f.exists()) { byte[] b = new byte[(int) f.length()]; java.io.FileInputStream in = new java.io.FileInputStream(f); in.read(b); in.close(); Pic.js = new String(b, "UTF-8"); } } catch (Throwable ignored) {} }
        if (Pic.js != null) v.evaluateJavascript(Pic.js, null);
        persistCookies();
        endSplash();
      }
      @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
        Uri u = r.getUrl();
        String host = u.getHost() == null ? "" : u.getHost().toLowerCase();
        String path = (u.getPath() == null ? "" : u.getPath()) + "?" + (u.getQuery() == null ? "" : u.getQuery());
        if (host.contains("hcaptcha") || host.contains("recaptcha")
            || (host.contains("google.com") && path.contains("recaptcha"))
            || host.contains("challenges.cloudflare") || host.contains("turnstile")
            || host.contains("captcha") || host.contains("funcaptcha") || host.contains("arkoselabs")
            || host.contains("datadome") || host.contains("perimeterx") || host.contains("px-cdn")
            || path.contains("cf-chl") || path.contains("/cdn-cgi/challenge")) {
          return new WebResourceResponse("text/plain", "utf-8", new ByteArrayInputStream(new byte[0]));
        }
        if (host.endsWith("srchpositive.com") || isAdHost(host)) {
          return new WebResourceResponse("text/plain", "utf-8", new ByteArrayInputStream(new byte[0]));
        }
        if (MainActivity.HOST.equals(u.getHost())) return Assets.open(WebAppActivity.this, u.getPath());
        if (r.isForMainFrame() && isMoviesHost(u.getHost()) && ("http".equals(u.getScheme()) || "https".equals(u.getScheme()))) {
          WebResourceResponse injected = injectHtml(u.toString());
          if (injected != null) return injected;
        }
        return null;
      }
      @Override public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
        if (r.isForMainFrame()) v.loadData("<body style='background:#000;color:#fff;display:flex;align-items:center;justify-content:center;height:90vh;text-align:center'>This site could not be reached.</body>", "text/html", "utf-8");
      }
    });
    web.setWebChromeClient(new WebChromeClient() {
      @Override public Bitmap getDefaultVideoPoster() { return Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888); }
      @Override public void onShowCustomView(View v, CustomViewCallback cb) {
        if (fullView == null) {
          int sy = 0;
          try { sy = web.getScrollY(); } catch (Throwable ignored) {}
          if (sy > 0 && !fsRetry) {
            // Fullscreen started while the page was scrolled (e.g. a player in another site's frame, which the page
            // script can't reach). The video layer would be mispositioned: reject it, scroll to top, request it again.
            fsRetry = true; restoreY = sy; savedY = 0;
            try { web.scrollTo(0, 0); } catch (Throwable ignored) {}
            try { web.evaluateJavascript("try{window.scrollTo(0,0);document.documentElement.scrollTop=0;if(document.body)document.body.scrollTop=0;}catch(e){}", null); } catch (Throwable ignored) {}
            try { cb.onCustomViewHidden(); } catch (Throwable ignored) {}
            web.postDelayed(() -> {
              try {
                web.evaluateJavascript(
                    "(function(){try{var vis=function(x){var r=x.getBoundingClientRect();return r.width>80&&r.height>80;};"
                        + "var c=[].slice.call(document.querySelectorAll('iframe,video')).filter(vis).sort(function(a,b){var A=a.getBoundingClientRect(),B=b.getBoundingClientRect();return B.width*B.height-A.width*A.height;})[0];"
                        + "if(!c)return;var f=c.requestFullscreen||c.webkitRequestFullscreen;if(f)f.call(c);}catch(e){}})();", null);
              } catch (Throwable ignored) {}
            }, 350);
            web.postDelayed(() -> { fsRetry = false; if (fullView == null) restoreY = 0; }, 4000);
            return;
          }
          savedY = sy;
          if (savedY == 0 && fsRetry && restoreY > 0) savedY = restoreY;
        } else if (fullView != v) {
          // fullscreen -> fullscreen (e.g. site fullscreen then player fullscreen): swap the view, don't reject it
          try { fullView.removeOnLayoutChangeListener(fsWatcher); } catch (Throwable ignored) {}
          try { fsLayer.removeView(fullView); } catch (Throwable ignored) {}
        }
        try { web.scrollTo(0, 0); } catch (Throwable ignored) {}
        try {
          web.evaluateJavascript(
              "(function(){try{window.__birchSavedY=window.__birchSavedY||window.pageYOffset||document.documentElement.scrollTop||0;"
                  + "window.scrollTo(0,0);if(window.pinVideo)pinVideo();}catch(e){}})();",
              null);
        } catch (Throwable ignored) {}
        fullView = v; fullCb = cb; fitCount = 0;
        v.setBackgroundColor(0xFF000000);
        try {
          if (v.getParent() instanceof android.view.ViewGroup) ((android.view.ViewGroup) v.getParent()).removeView(v);
        } catch (Throwable ignored) {}
        fsLayer.removeAllViews();
        fsLayer.addView(v, new FrameLayout.LayoutParams(-1, -1, Gravity.CENTER));
        fsLayer.setVisibility(View.VISIBLE);
        fsLayer.bringToFront();
        web.setVisibility(View.INVISIBLE);
        cursor.setVisibility(View.GONE);
        hideBars(getWindow().getDecorView());
        hideBars(root);
        hideBars(fsLayer);
        hideBars(v);
        v.addOnLayoutChangeListener(fsWatcher);
        v.requestFocus();
        fitFs();
        fsLayer.postDelayed(() -> fitFs(), 50);
        fsLayer.postDelayed(() -> fitFs(), 300);
        fsLayer.postDelayed(() -> fitFs(), 900);
      }
      @Override public boolean onCreateWindow(WebView v, boolean d, boolean g, android.os.Message m) { return false; }
      @Override public void onHideCustomView() {
        if (fullView != null) {
          try { fullView.removeOnLayoutChangeListener(fsWatcher); } catch (Throwable ignored) {}
          try { fsLayer.removeView(fullView); } catch (Throwable ignored) {}
        }
        fsLayer.removeAllViews();
        fsLayer.setVisibility(View.GONE);
        try { fsLayer.setLayoutParams(new FrameLayout.LayoutParams(-1, -1)); } catch (Throwable ignored) {}
        fullView = null; fullCb = null;
        web.setVisibility(View.VISIBLE);
        web.requestFocus();
        final int y = savedY;
        try { if (y > 0) web.scrollTo(0, y); } catch (Throwable ignored) {}
        try {
          web.evaluateJavascript(
              "(function(){try{if(window.unpinVideo)unpinVideo();var y=window.__birchSavedY||0;window.__birchSavedY=0;"
                  + "if(y>0){window.scrollTo(0,y);if(document.scrollingElement)document.scrollingElement.scrollTop=y;}}catch(e){}})();",
              null);
        } catch (Throwable ignored) {}
        hideBars(root);
        if (cursorMode) cursor.setVisibility(View.VISIBLE);
      }
    });
    root.addView(web);
    web.setDownloadListener((url, ua, cd, mime, len) -> {
      String name = URLUtil.guessFileName(url, cd, mime).toLowerCase();
      if (name.endsWith(".apk") || "application/vnd.android.package-archive".equals(mime)) installApk(url, ua);
      else Toast.makeText(this, "Birch OS can only install .apk files", Toast.LENGTH_LONG).show();
    });
    cursor = new View(this);
    GradientDrawable g = new GradientDrawable();
    g.setShape(GradientDrawable.OVAL); g.setColor(0xEEFFFFFF); g.setStroke(3, 0xFF000000);
    cursor.setBackground(g); cursor.setVisibility(View.GONE);
    cursor.setLayerType(View.LAYER_TYPE_HARDWARE, null);
    root.addView(cursor, new FrameLayout.LayoutParams(34, 34));
    fsLayer = new FrameLayout(this);
    fsLayer.setBackgroundColor(0xFF000000); fsLayer.setVisibility(View.GONE);
    root.addView(fsLayer, new FrameLayout.LayoutParams(-1, -1));
    try {
      splash = Splash.build(this);
      root.addView(splash, new FrameLayout.LayoutParams(-1, -1));
      Splash.play(splash);
      Splash.chime();
      splashAt = android.os.SystemClock.uptimeMillis();
      root.postDelayed(() -> endSplash(), 7000);
    } catch (Throwable t) { splash = null; }
    setContentView(root); hideBars(root);
    String url = getIntent().getStringExtra("url");
    if (url != null) { try { homeBase = base(Uri.parse(url).getHost()); } catch (Throwable t) { homeBase = ""; } }
    // Continue-watching opens a deep link on the real site (not the bundled app tile): keep skipping the profile page for those
    try { profBypass = url != null && !MainActivity.HOST.equals(Uri.parse(url).getHost()); } catch (Throwable t) { profBypass = false; }
    web.loadUrl(url == null ? "about:blank" : url);
    String ctl = "ask each time";
    try { ctl = getSharedPreferences("birch", MODE_PRIVATE).getString("webctl", "ask each time"); } catch (Throwable ignored) {}
    if (ctl.startsWith("always cursor")) {
      root.post(() -> {
        cursorMode = true; cx = Math.max(100, root.getWidth() / 2f); cy = Math.max(100, root.getHeight() / 2f);
        cursor.setVisibility(View.VISIBLE); placeCursor(); web.requestFocus();
      });
    } else if (ctl.startsWith("always arrows")) {
      cursorMode = false; web.requestFocus();
    } else {
      showChooser();
    }
  }

  private boolean recovering;
  void recoverFromRendererDeath() {
    if (recovering) return;
    recovering = true;
    try {
      android.content.SharedPreferences sp = getSharedPreferences("birch", MODE_PRIVATE);
      long now = System.currentTimeMillis(), last = sp.getLong("rgone", 0);
      sp.edit().putLong("rgone", now).apply();
      Toast.makeText(this, "Page ran out of memory - reloading", Toast.LENGTH_SHORT).show();
      if (now - last > 8000) {
        // fresh activity + fresh renderer, same page
        android.content.Intent i = new android.content.Intent(getIntent());
        i.addFlags(android.content.Intent.FLAG_ACTIVITY_NO_ANIMATION);
        startActivity(i);
      }
    } catch (Throwable ignored) {}
    finish();
  }
  @Override public void onTrimMemory(int level) {
    super.onTrimMemory(level);
    try { if (level >= TRIM_MEMORY_RUNNING_LOW && web != null) web.clearCache(false); } catch (Throwable ignored) {}
  }

  @Override protected void onPause() {
    persistCookies(); stopLoop();
    try { web.onPause(); } catch (Throwable ignored) {}
    super.onPause();
  }
  @Override protected void onResume() {
    super.onResume();
    try { web.onResume(); } catch (Throwable ignored) {}
    persistCookies();
  }
  @Override protected void onDestroy() {
    // Fully release the WebView (otherwise every opened app leaves a renderer + JS heap behind -> slowdown over time)
    try { persistCookies(); } catch (Throwable ignored) {}
    try {
      stopLoop();
      web.stopLoading();
      web.setWebChromeClient(null);
      web.setWebViewClient(null);
      if (web.getParent() instanceof android.view.ViewGroup) ((android.view.ViewGroup) web.getParent()).removeView(web);
      web.removeAllViews();
      web.destroy();
    } catch (Throwable ignored) {}
    super.onDestroy();
    if (!recovering) { try { android.os.Process.killProcess(android.os.Process.myPid()); } catch (Throwable ignored) {} }
  }
  @Override public void onWindowFocusChanged(boolean has) { super.onWindowFocusChanged(has); if (has) hideBars(getWindow().getDecorView()); }

  void showChooser() {
    LinearLayout box = new LinearLayout(this);
    box.setOrientation(LinearLayout.VERTICAL); box.setGravity(Gravity.CENTER); box.setPadding(60, 50, 60, 50);
    GradientDrawable bg = new GradientDrawable(); bg.setColor(0xF0181820); bg.setCornerRadius(36); box.setBackground(bg);
    TextView t = new TextView(this); t.setText("How do you want to control this app?"); t.setTextColor(Color.WHITE); t.setTextSize(22); t.setPadding(0, 0, 0, 30); box.addView(t);
    LinearLayout row = new LinearLayout(this); row.setGravity(Gravity.CENTER);
    Button sel = btn("Select (arrows)"), cur = btn("Cursor (mouse)");
    sel.setOnClickListener(v -> pick(false)); cur.setOnClickListener(v -> pick(true));
    row.addView(sel); row.addView(cur); box.addView(row); chooser = box;
    root.addView(box, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
    cur.requestFocus();
  }

  Button btn(String label) {
    Button b = new Button(this); b.setText(label); b.setAllCaps(false); b.setTextSize(18); b.setTextColor(Color.WHITE); b.setPadding(40, 24, 40, 24); b.setFocusable(true);
    b.setOnFocusChangeListener((v, f) -> { GradientDrawable d = new GradientDrawable(); d.setCornerRadius(24); d.setColor(f ? 0xFFFFFFFF : 0x33FFFFFF); v.setBackground(d); ((Button) v).setTextColor(f ? 0xFF000000 : 0xFFFFFFFF); });
    GradientDrawable d = new GradientDrawable(); d.setCornerRadius(24); d.setColor(0x33FFFFFF); b.setBackground(d);
    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT); lp.setMargins(16, 0, 16, 0); b.setLayoutParams(lp);
    return b;
  }

  void pick(boolean c) {
    cursorMode = c; root.removeView(chooser); chooser = null;
    if (c) { cx = Math.max(100, root.getWidth() / 2f); cy = Math.max(100, root.getHeight() / 2f); cursor.setVisibility(View.VISIBLE); placeCursor(); }
    web.requestFocus();
  }

  void placeCursor() { cursor.setTranslationX(cx - 17f); cursor.setTranslationY(cy - 17f); }
  void kick() {
    if (looping) return;
    looping = true;
    lastFrame = 0L;
    Choreographer.getInstance().postFrameCallback(frame);
  }
  void stopLoop() {
    looping = false;
    hd = hu = hr = hl = false;
    vy = vx = 0f;
  }
  void tap() {
    long now = SystemClock.uptimeMillis();
    MotionEvent down = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, cx, cy, 0);
    MotionEvent up = MotionEvent.obtain(now, now + 60, MotionEvent.ACTION_UP, cx, cy, 0);
    down.setSource(4098);
    up.setSource(4098);
    web.dispatchTouchEvent(down);
    web.dispatchTouchEvent(up);
    down.recycle();
    up.recycle();
  }

  long lastEdgeJs;
  float lastHx = -1f, lastHy = -1f;
  Choreographer.FrameCallback frame = new Choreographer.FrameCallback() {
    @Override public void doFrame(long frameTimeNanos) {
      if (!looping || !cursorMode) {
        looping = false;
        return;
      }
      float dt = lastFrame == 0 ? 0.016f : Math.min(0.05f, (frameTimeNanos - lastFrame) / 1.0e9f);
      lastFrame = frameTimeNanos;
      int ax = (hr ? 1 : 0) - (hl ? 1 : 0);
      int ay = (hd ? 1 : 0) - (hu ? 1 : 0);
      if (ax == 0) {
        vx -= vx * Math.min(1f, dt * 14f);
      } else {
        float f = ax;
        vx += f * 2600f * dt;
        if (vx * f < 260f) vx = f * 260f;
      }
      if (ay == 0) {
        vy -= vy * Math.min(1f, dt * 14f);
      } else {
        float f2 = ay;
        vy += 2600f * f2 * dt;
        if (vy * f2 < 260f) vy = f2 * 260f;
      }
      vx = Math.max(-1500f, Math.min(1500f, vx));
      vy = Math.max(-1500f, Math.min(1500f, vy));
      float w = Math.max(1, root.getWidth());
      float h = Math.max(1, root.getHeight());
      cx += vx * dt;
      cy += vy * dt;
      if ((cy < 50f && vy < 0f) || (cy > h - 50f && vy > 0f)) {
        int amount = (int) (vy * dt * 2f);
        if (amount != 0) {
          // Native scroll only. The JS fallback runs at most ~8x/sec and only when native scroll didn't move
          // (pages that scroll an inner element), instead of calling into the WebView on every frame.
          int before = web.getScrollY();
          if (amount < 0) { if (before > 0) web.scrollBy(0, Math.max(amount, -before)); }
          else { web.scrollBy(0, amount); }
          if (web.getScrollY() < 0) web.scrollTo(0, 0);
          long nowMs = SystemClock.uptimeMillis();
          if (web.getScrollY() == before && nowMs - lastEdgeJs > 120L) {
            lastEdgeJs = nowMs;
            web.evaluateJavascript(
                "(function(){try{var se=document.scrollingElement||document.documentElement||document.body;if(!se)return;"
                    + "var max=Math.max(0,(se.scrollHeight||0)-(window.innerHeight||0));"
                    + "var cur=(se.scrollTop||window.pageYOffset||0);"
                    + "var t=Math.max(0,Math.min(max,cur+(" + (amount * 8) + ")));"
                    + "if(t!==cur){se.scrollTop=t;window.scrollTo(0,t);}"
                    + "}catch(e){}})();",
                null);
          }
        }
      }
      cx = Math.max(0f, Math.min(w - 1f, cx));
      cy = Math.max(0f, Math.min(h - 1f, cy));
      placeCursor();
      if (Math.abs(cx - lastHx) >= 1f || Math.abs(cy - lastHy) >= 1f) {
        lastHx = cx; lastHy = cy;
        long t = SystemClock.uptimeMillis();
        MotionEvent hover = MotionEvent.obtain(t, t, MotionEvent.ACTION_HOVER_MOVE, cx, cy, 0);
        hover.setSource(4098);
        web.dispatchGenericMotionEvent(hover);
        hover.recycle();
      }
      if (ax != 0 || ay != 0 || Math.abs(vx) > 5f || Math.abs(vy) > 5f) {
        Choreographer.getInstance().postFrameCallback(this);
      } else {
        looping = false;
        lastFrame = 0L;
      }
    }
  };

  // ---- fullscreen remote: OK = play/pause, Left/Right = -/+10s (hold = faster) ----
  boolean passingKey;
  long holdStart, lastSeekAt;
  TextView osd;
  final Runnable hideOsd = () -> { if (osd != null) osd.animate().alpha(0f).setDuration(200).start(); };

  void showOsd(String t) {
    try {
      if (osd == null) {
        osd = new TextView(this); osd.setTextColor(Color.WHITE); osd.setTextSize(28f); osd.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        osd.setPadding(40, 18, 40, 18);
        GradientDrawable g = new GradientDrawable(); g.setColor(0xB0000000); g.setCornerRadius(40f); osd.setBackground(g);
      }
      osd.setText(t);
      if (osd.getParent() == null) {
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        lp.bottomMargin = 110;
        fsLayer.addView(osd, lp);
      }
      osd.bringToFront(); osd.animate().cancel(); osd.setAlpha(1f);
      osd.removeCallbacks(hideOsd); osd.postDelayed(hideOsd, 900);
    } catch (Throwable ignored) {}
  }

  void passKey(final int code) {
    runOnUiThread(() -> {
      try {
        passingKey = true;
        // OK/Enter on a player we can't reach becomes Space (toggles play/pause) - a real click would trigger the player's ad redirect
        int send = (code == KeyEvent.KEYCODE_DPAD_CENTER || code == KeyEvent.KEYCODE_ENTER || code == KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE
            || code == KeyEvent.KEYCODE_MEDIA_PLAY || code == KeyEvent.KEYCODE_MEDIA_PAUSE) ? KeyEvent.KEYCODE_SPACE : code;
        super.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, send));
        super.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, send));
      } catch (Throwable ignored) {}
      passingKey = false;
    });
  }

  boolean fsMediaKey(KeyEvent e) {
    int kc = e.getKeyCode();
    boolean center = kc == KeyEvent.KEYCODE_DPAD_CENTER || kc == KeyEvent.KEYCODE_ENTER || kc == KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE
        || kc == KeyEvent.KEYCODE_MEDIA_PLAY || kc == KeyEvent.KEYCODE_MEDIA_PAUSE;
    boolean left = kc == KeyEvent.KEYCODE_DPAD_LEFT || kc == KeyEvent.KEYCODE_MEDIA_REWIND;
    boolean right = kc == KeyEvent.KEYCODE_DPAD_RIGHT || kc == KeyEvent.KEYCODE_MEDIA_FAST_FORWARD;
    if (!center && !left && !right) return false;
    if (e.getAction() != KeyEvent.ACTION_DOWN) return true;
    final int rc = e.getRepeatCount();
    final int code = kc;
    long now = SystemClock.uptimeMillis();
    if (center) {
      if (rc > 0) return true;
      web.evaluateJavascript("window.__birchToggle?__birchToggle():0", r -> {
        if ("1".equals(r)) showOsd("\u25B6  Play");
        else if ("2".equals(r)) showOsd("\u23F8  Paused");
        else passKey(code);
      });
      return true;
    }
    final int dir = left ? -1 : 1;
    int step;
    if (rc == 0) { holdStart = now; lastSeekAt = now; step = 10; }
    else {
      if (now - lastSeekAt < 220L) return true;
      lastSeekAt = now;
      step = 6 + (int) Math.min(14L, (now - holdStart) / 600L);
    }
    final int st = step;
    web.evaluateJavascript("window.__birchSeek?__birchSeek(" + (dir * st) + "):0", r -> {
      if ("1".equals(r)) showOsd((dir < 0 ? "\u23EA  -" : "\u23E9  +") + st + "s");
      else if (rc == 0) passKey(code);
    });
    return true;
  }

  @Override public boolean dispatchKeyEvent(KeyEvent e) {
    if (fullView != null && !passingKey && fsMediaKey(e)) return true;
    if (chooser != null || !cursorMode || fullView != null) return super.dispatchKeyEvent(e);
    int code = e.getKeyCode();
    boolean down = e.getAction() == KeyEvent.ACTION_DOWN;
    if (code == KeyEvent.KEYCODE_DPAD_CENTER || code == KeyEvent.KEYCODE_ENTER) {
      if (down && e.getRepeatCount() == 0) tap();
      return true;
    }
    if (code == KeyEvent.KEYCODE_DPAD_LEFT) { hl = down; if (down) kick(); return true; }
    if (code == KeyEvent.KEYCODE_DPAD_RIGHT) { hr = down; if (down) kick(); return true; }
    if (code == KeyEvent.KEYCODE_DPAD_UP) { hu = down; if (down) kick(); return true; }
    if (code == KeyEvent.KEYCODE_DPAD_DOWN) { hd = down; if (down) kick(); return true; }
    if (code == KeyEvent.KEYCODE_BACK && e.getAction() == KeyEvent.ACTION_UP) {
      if (web.canGoBack()) { web.goBack(); return true; }
      finish(); return true;
    }
    return super.dispatchKeyEvent(e);
  }

  @Override public void onBackPressed() {
    if (chooser != null) { pick(false); return; }
    if (pseudoFs) { try { web.evaluateJavascript("window.__birchPseudoOff&&__birchPseudoOff()", null); } catch (Throwable ignored) {} pseudoFs = false; return; }
    if (fullView != null && fullCb != null) { fullCb.onCustomViewHidden(); return; }
    if (web.canGoBack()) web.goBack(); else finish();
  }

  void installApk(String url, String ua) {
    Toast.makeText(this, "Downloading…", Toast.LENGTH_SHORT).show();
    new Thread(() -> {
      try {
        File out = new File(getCacheDir(), "download.apk");
        Dl.fetch(url, ua, out, null);
        Dl.install(WebAppActivity.this, out);
      } catch (Throwable t) {
        runOnUiThread(() -> Toast.makeText(this, "Download failed", Toast.LENGTH_LONG).show());
      }
    }).start();
  }

  class WatchBridge {
    @JavascriptInterface public void save(String json) { Watch.save(WebAppActivity.this, json); }
    @JavascriptInterface public void pseudo(boolean on) { pseudoFs = on; }
    @JavascriptInterface public void kick() { runOnUiThread(() -> { try {
      fitFs();
      if (fullView != null) { fullView.requestLayout(); fullView.invalidate(); }
      web.scrollBy(0, 1); web.scrollBy(0, -1);
    } catch (Throwable ignored) {} }); }
    @JavascriptInterface public void topNow() { runOnUiThread(() -> { try { web.scrollTo(0, 0); } catch (Throwable ignored) {} }); }
  }
}
