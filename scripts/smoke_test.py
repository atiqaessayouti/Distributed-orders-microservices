"""Exécuter après docker compose up --build -d. Python 3, sans bibliothèque externe."""
import json, time, uuid, urllib.request, urllib.error, urllib.parse, datetime
from decimal import Decimal
BASE='http://localhost:8080/api/'
def call(url,method='GET',body=None,token=None,form=False):
 headers={}
 if token: headers['Authorization']='Bearer '+token
 if body is not None:
  headers['Content-Type']='application/x-www-form-urlencoded' if form else 'application/json'
  body=(urllib.parse.urlencode(body) if form else json.dumps(body)).encode()
 with urllib.request.urlopen(urllib.request.Request(url,data=body,headers=headers,method=method),timeout=20) as r:
  raw=r.read();return json.loads(raw) if raw else None
try:
 call(BASE+'customers')
 raise AssertionError('API accessible sans JWT')
except urllib.error.HTTPError as e: assert e.code==401,e.code
print('OK: API protégée')
token=call('http://localhost:8180/realms/orders/protocol/openid-connect/token','POST',{'grant_type':'password','client_id':'orders-test','username':'demo','password':'Demo123!'},form=True)['access_token']
def api(path,method='GET',data=None):return call(BASE+path,method,data,token)
def wait(path,predicate=lambda x:True):
 for i in range(45):
  try:
   r=api(path)
   if predicate(r):return r
  except urllib.error.HTTPError as e:
   if e.code not in (404,503):raise
  time.sleep(1)
 raise AssertionError('Projection indisponible: '+path)
def create(path,body):
 id=api(path,'POST',body)['id'];wait(path+'/'+id);return id
suffix=uuid.uuid4().hex[:8]
c=create('customers',{'nom':'Client '+suffix,'adresse':'Rabat','email':suffix+'@example.test','telephone':'0600000000'})
cat=create('categories',{'nom':'Informatique '+suffix,'description':'Matériel'})
p=create('products',{'nom':'Clavier '+suffix,'prix':100,'quantiteStock':20,'etat':'DISPONIBLE','categoryId':cat})
api('products/'+p+'/stock','PATCH',{'quantiteStock':15,'etat':'DISPONIBLE'});wait('products/'+p,lambda r:r['quantiteStock']==15)
print('OK: client, catégorie, produit et stock projetés')
date=datetime.date.today().isoformat(); start=time.time()
order={'customerId':c,'dateCommande':date,'dateLivraison':None,'adresseLivraison':'Rabat','lignes':[{'id':str(uuid.uuid4()),'productId':p,'quantite':2,'prixUnitaire':100,'remise':10}]}
o=create('orders',order)
assert wait('orders/'+o)['statut']=='CREE'
for state in ['ACTIVEE','EN_PREPARATION','EXPEDIEE','LIVREE']:
 api('orders/'+o+'/status','PATCH',{'statut':state,'dateLivraison':date if state=='LIVREE' else None});wait('orders/'+o,lambda r:r['statut']==state)
print('OK: création et transitions')
windows=wait('analytics/windows',lambda arr:any(datetime.datetime.fromisoformat(w['fin'].replace('Z','+00:00')).timestamp()>=start and Decimal(str(w['total']))>=180 and w['nombre']>=1 for w in arr))
print('OK: analytics, total attendu de cette commande = 180. Fenêtres:',windows[-3:])
print('TEST TERMINÉ')
