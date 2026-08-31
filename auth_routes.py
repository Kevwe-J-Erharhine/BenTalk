from sqlalchemy.orm import Session
from auth import hash_password, create_access_token, authenticate_user, get_current_user, ACCESS_TOKEN_EXPIRE_MINUTES, verify_password
import model, schema
from database import get_db
from fastapi import Depends, HTTPException, APIRouter, status
from fastapi.security import OAuth2PasswordRequestForm
from datetime import timedelta

router= APIRouter()
@router.post("/signup", response_model = schema.UserOut)
def sign_up(user: schema.UserCreate, db: Session = Depends(get_db)):
    print("entered signup")
    existing_user = db.query(model.User).filter((model.User.username == user.username) | (model.User.email == user.email)).first()
    if existing_user:
        raise HTTPException(status_code= 400, detail= "Username already exists")
    hash_pwd = hash_password(user.password)
    db_user = model.User(
        username = user.username,
        full_name = user.full_name,
        matric_id = user.matric_id,
        faculty= user.faculty,
        department= user.department,
        password= hash_pwd,
        bio= getattr(user, "bio", None),
        profile_picture_url= getattr(user, "profile_picture_url", None),
        session= user.session,
        level= user.level,
        email= user.email
    )
    db.add(db_user)
    db.commit()
    db.refresh(db_user)
    return db_user

@router.post("/login")
def login( request: schema.LoginRequest, db: Session = Depends(get_db)):
    print("entered login")
    print("Login attempt:", request.identifier)
    db_user = (db.query(model.User).filter((model.User.username == request.identifier) |(model.User.email == request.identifier) | (model.User.matric_id == request.identifier)).first())
    print(db_user)
    if not db_user:
        raise HTTPException(status_code= 400, detail= "incorrect username or password")
    if not verify_password(request.password, db_user.password):
        raise HTTPException(status_code= 400, detail ="incorrect username or password")
    access_token_expires = timedelta(minutes= ACCESS_TOKEN_EXPIRE_MINUTES)
    access_token = create_access_token(
        data= {"sub": db_user.username}, expires_delta= access_token_expires
    )
    return {
        "access_token": access_token,
        "token_type": "bearer",
        "user": {
            "id": db_user.id,
            "username": db_user.username,
            "email": db_user.email,
            "matric_id": db_user.matric_id,
        },
    }