import React from 'react';
import { assets } from '../assets/assets.js';
import { useNavigate } from 'react-router-dom';
import { ArrowRight } from 'lucide-react';
import { useAuth } from '../hooks/useAuth.js';

const Navbar = () => {
  const navigate = useNavigate();
  const { user, logout } = useAuth();

  return (
    <div className='fixed z-5 w-full backdrop-blur-2xl flex justify-between items-center py-3 px-4 sm:px-20 xl:px-32'>
      <img src={assets.logo} alt="logo" className='w-32 sm:w-44 cursor-pointer' onClick={() => navigate('/')} />

      {
        user
          ? (
            <div className='flex items-center gap-2'>
              <span>{user.fullName}</span>
              <button onClick={logout} className='bg-red-500 text-white px-4 py-2 rounded'>Logout</button>
            </div>
          ) : (
            <button onClick={() => navigate('/ai')} className='flex items-center gap-2 rounded-full text-sm cursor-pointer bg-primary text-white px-10 py-2.5'>Get started <ArrowRight className='w-4 h-4' /></button>
          )
      }

    </div>
  )
}

export default Navbar
