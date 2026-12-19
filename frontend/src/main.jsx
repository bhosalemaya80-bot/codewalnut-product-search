import React, {useEffect,useState} from 'react';
import {createRoot} from 'react-dom/client';
import 'bootstrap/dist/css/bootstrap.min.css';
function App(){
  const [q,setQ]=useState(''); const [category,setCategory]=useState(''); const [page,setPage]=useState(0);
  const [data,setData]=useState(null); const [loading,setLoading]=useState(true); const [error,setError]=useState('');
  useEffect(()=>{
    const controller=new AbortController(); let current=true;
    setLoading(true); setError(''); setData(null);
    const timer=setTimeout(async()=>{
      try {
        const params=new URLSearchParams({q,category,page:String(page),size:'20'});
        const response=await fetch('/api/products/search?'+params,{signal:controller.signal});
        if(!response.ok) throw new Error(`Search failed (${response.status})`);
        const result=await response.json(); if(current) setData(result);
      } catch(e){if(current && e.name!=='AbortError') setError(e.message);}
      finally{if(current) setLoading(false);}
    },300);
    return ()=>{current=false;clearTimeout(timer);controller.abort();};
  },[q,category,page]);
  return <main className="container py-5" style={{maxWidth:1000}}>
    <h1>Product catalog</h1><p className="text-secondary">Search active products by name prefix and category.</p>
    <div className="row g-3 mb-4"><div className="col-md-8"><label htmlFor="q" className="form-label">Product name prefix</label><input id="q" className="form-control" value={q} maxLength={80} onChange={e=>{setQ(e.target.value);setPage(0);}} placeholder="e.g. Alpha"/></div>
    <div className="col-md-4"><label htmlFor="category" className="form-label">Category</label><select id="category" className="form-select" value={category} onChange={e=>{setCategory(e.target.value);setPage(0);}}><option value="">All categories</option>{['TOOLS','OFFICE','ELECTRONICS'].map(c=><option key={c}>{c}</option>)}</select></div></div>
    <div aria-live="polite">{loading&&<p>Loading products…</p>}{error&&<p role="alert" className="alert alert-danger">{error}</p>}{data&&<><p>{data.total} matching products</p>{data.items.length===0?<p>No products found.</p>:<div className="table-responsive"><table className="table table-striped"><thead><tr><th scope="col">Name</th><th scope="col">Category</th><th scope="col">Price</th></tr></thead><tbody>{data.items.map(p=><tr key={p.id}><td>{p.name}</td><td>{p.category}</td><td>{(p.priceCents/100).toLocaleString('en-US',{style:'currency',currency:'USD'})}</td></tr>)}</tbody></table></div>}</>}</div>
    <nav aria-label="Search pages" className="d-flex align-items-center justify-content-between"><button className="btn btn-outline-primary" disabled={loading||page===0} onClick={()=>setPage(p=>p-1)}>Previous</button><span>{data?.totalPages ? `Page ${page+1} of ${data.totalPages}`:'No pages'}</span><button className="btn btn-outline-primary" disabled={loading||!data||page>=data.totalPages-1||page>=1000} onClick={()=>setPage(p=>p+1)}>Next</button></nav>
  </main>;
}
createRoot(document.getElementById('root')).render(<App/>);
