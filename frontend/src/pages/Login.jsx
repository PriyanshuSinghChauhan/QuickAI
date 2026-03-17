import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../hooks/useAuth.js';
import toast from 'react-hot-toast';
import { assets } from '../assets/assets.js';

const Login = () => {
  const [state, setState] = useState('Sign Up');
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [visibility, setVisibility] = useState('Hide');
  const { token, login } = useAuth();
  const navigate = useNavigate();

  useEffect(() => {
    if(token) {
      navigate('/ai');
    }
  }, [token, navigate]);

  const handleSubmit = async (e) => {
    try {
      e.preventDefault();

      let res;

      if (state === 'Sign Up') {
        res = await fetch(`${import.meta.env.VITE_BASE_URL}/api/auth/register`, {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json'
          },
          body: JSON.stringify({ name, email, password })
        });
      } else {
        res = await fetch(`${import.meta.env.VITE_BASE_URL}/api/auth/login`, {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json'
          },
          body: JSON.stringify({ email, password })
        });
      }

      const data = await res.json();

      if (data.success) {
        login(data.email, data.token);
        toast.success((state === 'Sign Up' ? 'Signed up' : 'Logged in') + ' successfully!');
      } else {
        toast.error(data.message);
      }

    } catch (error) {
      toast.error(error.message);
    }
  };

  return (
    <div className='flex items-center justify-center min-h-screen px-6 sm:px-0 bg-gradient-to-br from-blue-200 to-purple-400'>

      <img onClick={() => navigate('/')} src={assets.logo} alt="" className='absolute left-4 sm:left-32 top-3 w-28 sm:w-44 cursor-pointer'/>
      
      <div className='bg-slate-900 p-10 rounded-lg shadow-lg w-full sm:w-96 text-indigo-300 text-sm'>

        <h2 className='text-3xl font-semibold text-white text-center mb-3'>{state === 'Sign Up' ? 'Create Account' : 'Login'}</h2>

        <p className='text-center text-sm mb-6'>{state === 'Sign Up' ? 'Create your account' : 'Login to your account!'}</p>

        <form onSubmit={handleSubmit}>

          {state === 'Sign Up' && (
            <div className='mb-4 flex items-center gap-3 w-full px-5 py-2.5 rounded-full bg-[#333A5C]'>
              <img src={assets.person_icon} alt="" />
              <input
                type='text'
                value={name}
                onChange={(e) => setName(e.target.value)}
                placeholder='Full Name'
                className='bg-transparent outline-none'
                required
              />
            </div>
          )}

          <div className='mb-4 flex items-center gap-3 w-full px-5 py-2.5 rounded-full bg-[#333A5C]'>
            <img src={assets.mail_icon} alt="" />
            <input
              type='email'
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder='Email id'
              className='bg-transparent outline-none'
              required
            />
          </div>

          <div className='mb-4 flex items-center gap-3 w-full px-5 py-2.5 rounded-full bg-[#333A5C]'>
            <img src={assets.lock_icon} alt="" />
            <input
              type={visibility === "Hide" ? "password" : "text"}
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder='Password'
              className='bg-transparent outline-none flex-1'
              required
            />
            <div>
              <img
                onClick={() => setVisibility(visibility === 'Hide' ? 'Show' : 'Hide')}
                src={visibility === 'Hide' ? assets.eye_slash : assets.eye}
                alt=""
                className='w-5 h-5 cursor-pointer opacity-70 hover:opacity-100'
              />
            </div>
          </div>

          {state === 'Login' && (
            <p className='mb-4 text-indigo-500 cursor-pointer'>Forgot password?</p>
          )}

          <button type='submit' className='w-full py-2.5 rounded-full bg-gradient-to-r from-indigo-500 to-indigo-900 text-white font-medium'>
            {state}
          </button>

        </form>

        {state === 'Sign Up' ? (
          <p className='text-gray-400 text-center text-xs mt-4'>Already have an account?{' '}
            <span onClick={() => setState('Login')} className='text-blue-400 cursor-pointer underline'>Login here</span>
          </p>
        ) : (
          <p className='text-gray-400 text-center text-xs mt-4'>Don't have an account?{' '}
            <span onClick={() => setState('Sign Up')} className='text-blue-400 cursor-pointer underline'>Sign up</span>
          </p>
        )}

      </div>
    </div>
  );
};

export default Login;