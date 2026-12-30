import { useEffect, useMemo, useState, type FormEvent } from 'react'
import {Alert, Badge, Button, Card, Col, Container, Form, Navbar, Row, Spinner, Table,} from 'react-bootstrap'
import './App.css'
import { ApiError } from './services/api'
import {authenticate, createAuthorizationHeader,} from './services/authService'
import { getProducts } from './services/productService'
import { submitCheckout } from './services/checkoutService'
import type { Product } from './types/product'
import type {CartItem, CheckoutResponse, PaymentMethod,} from './types/cart'

const SESSION_STORAGE_KEY = 'ecommerce-session'
const CART_STORAGE_KEY = 'ecommerce-cart'
const PAYMENT_METHOD_STORAGE_KEY = 'ecommerce-payment-method'

function App() {
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [authorization, setAuthorization] = useState<string | null>(null)
  const [restoringSession, setRestoringSession] = useState(true)
  const [authenticatedUsername, setAuthenticatedUsername] = useState('')
  const [customerId, setCustomerId] = useState<number | null>(null)
  const [products, setProducts] = useState<Product[]>([])
  const [cart, setCart] = useState<CartItem[]>([])
  const [quantityInputs, setQuantityInputs] = useState<Record<number, string>>({})
  const [paymentMethod, setPaymentMethod] = useState<PaymentMethod>('CREDIT_CARD')
  const [loading, setLoading] = useState(false)
  const [checkingOut, setCheckingOut] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [orderConfirmation, setOrderConfirmation] = useState<CheckoutResponse | null>(null)

  useEffect(() => {
    let isCurrent = true

    async function restoreSession() {
      try {
        const savedSession = sessionStorage.getItem(SESSION_STORAGE_KEY)

        if (!savedSession) {
          if (isCurrent) {setRestoringSession(false)}
          return
        }

        const parsedSession: unknown = JSON.parse(savedSession)

        if (
            typeof parsedSession !== 'object' ||
            parsedSession === null ||
            !('authorization' in parsedSession) ||
            typeof parsedSession.authorization !== 'string'
        ) {
          throw new Error('Invalid saved session.')
        }

        const savedAuthorization = parsedSession.authorization

        // Restore the previously selected payment method.
        const savedPaymentMethod = sessionStorage.getItem(
            PAYMENT_METHOD_STORAGE_KEY,
        )

        const restoredPaymentMethod: PaymentMethod =
            savedPaymentMethod === 'BANK_TRANSFER'
                ? 'BANK_TRANSFER'
                : 'CREDIT_CARD'

        // Verify the saved sign-in with the backend.
        const authResult = await authenticate(savedAuthorization)
        const productList = await getProducts(savedAuthorization)

        // Restore cart quantities using the latest product information.
        const savedCartText = sessionStorage.getItem(CART_STORAGE_KEY)
        let restoredCart: CartItem[] = []

        if (savedCartText) {
          const parsedCart: unknown = JSON.parse(savedCartText)

          if (Array.isArray(parsedCart)) {
            restoredCart = parsedCart.flatMap((savedItem) => {
              if (
                  typeof savedItem !== 'object' ||
                  savedItem === null ||
                  !('productId' in savedItem) ||
                  !('quantity' in savedItem) ||
                  typeof savedItem.productId !== 'number' ||
                  typeof savedItem.quantity !== 'number' ||
                  !Number.isInteger(savedItem.quantity) ||
                  savedItem.quantity < 1
              ) {
                return []
              }

              const product = productList.find(
                  (item) => item.productId === savedItem.productId,
              )

              if (!product || product.quantity <= 0) {
                return []
              }

              return [{
                product,
                quantity: savedItem.quantity,
              }]
            })
          }
        }

        if (!isCurrent) return

        setAuthorization(savedAuthorization)
        setAuthenticatedUsername(authResult.username)
        setCustomerId(authResult.customerId)
        setProducts(productList)
        setCart(restoredCart)
        setPaymentMethod(restoredPaymentMethod)
        setQuantityInputs(
            Object.fromEntries(
                restoredCart.map((item) => [
                  item.product.productId,
                  String(item.quantity),
                ]),
            ),
        )
      } catch (err) {
        if (!isCurrent) return

        if (err instanceof ApiError && err.status === 401) {
          sessionStorage.removeItem(SESSION_STORAGE_KEY)
          sessionStorage.removeItem(CART_STORAGE_KEY)
          setError('Your saved sign-in is no longer valid. Please sign in again.')
        } else {
          setError(
              'Unable to restore your previous session. Check that Spring Boot is running, then refresh.',
          )
        }
      } finally {
        if (isCurrent) {
          setRestoringSession(false)
        }
      }
    }

    void restoreSession()

    return () => {
      isCurrent = false
    }
  }, [])

  useEffect(() => {
    if (!authorization) return

    const savedCart = cart.map((item) => ({
      productId: item.product.productId,
      quantity: item.quantity,
    }))

    sessionStorage.setItem(CART_STORAGE_KEY, JSON.stringify(savedCart),)
  }, [authorization, cart])

  useEffect(() => {
    if (!authorization) return

    sessionStorage.setItem(PAYMENT_METHOD_STORAGE_KEY, paymentMethod,)
  }, [authorization, paymentMethod])

  const subtotal = useMemo(
      () =>
          cart.reduce(
              (sum, item) =>
                  sum + Number(item.product.price) * item.quantity,
              0,
          ),
      [cart],
  )
  const gst = Number((subtotal * 0.05).toFixed(2))
  const qst = Number((subtotal * 0.09975).toFixed(2))
  const total = Number((subtotal + gst + qst).toFixed(2))

  async function handleLogin(event: FormEvent<HTMLFormElement>) {
    sessionStorage.removeItem(SESSION_STORAGE_KEY)
    sessionStorage.removeItem(CART_STORAGE_KEY)
    sessionStorage.removeItem(PAYMENT_METHOD_STORAGE_KEY)
    event.preventDefault()

    setError('')
    setSuccess('')
    setLoading(true)

    try {
      const authHeader = createAuthorizationHeader(username, password)
      const authResult = await authenticate(authHeader)
      const productList = await getProducts(authHeader)
      sessionStorage.setItem(
          SESSION_STORAGE_KEY,
          JSON.stringify({authorization: authHeader,}),
      )

      setAuthorization(authHeader)
      setAuthenticatedUsername(authResult.username)
      setCustomerId(authResult.customerId)
      setProducts(productList)
      setCart([])
      setPaymentMethod('CREDIT_CARD')
      setPassword('')
      setSuccess('You have successfully signed in.')
    } catch (err) {
      if (err instanceof ApiError) {
        setError(
            err.status === 401
                ? 'Invalid username or password.'
                : err.message,
        )
      } else {
        setError('Unable to connect to the server. Make sure Spring Boot is running.',)
      }
    } finally {
      setLoading(false)
    }
  }

  function handleLogout() {
    // Remove saved session and cart information.
    sessionStorage.removeItem('ecommerce-session')
    sessionStorage.removeItem('ecommerce-cart')
    sessionStorage.removeItem(PAYMENT_METHOD_STORAGE_KEY)

    // Reset the application state.
    setAuthorization(null)
    setAuthenticatedUsername('')
    setCustomerId(null)
    setProducts([])
    setCart([])
    setPaymentMethod('CREDIT_CARD')
    setQuantityInputs({})
    setUsername('')
    setPassword('')
    setError('')
    setSuccess('')
    setOrderConfirmation(null)
  }

  function addToCart(product: Product) {
    setError('')
    setSuccess('')
    setOrderConfirmation(null)

    if (product.quantity <= 0 || product.productStatus === 'OUT_OF_STOCK') {
      setError('This product is currently out of stock.')
      return
    }

    setCart((currentCart) => {
      const existing = currentCart.find(
          (item) => item.product.productId === product.productId,
      )

      if (existing) {
        if (existing.quantity >= product.quantity) {
          setError('You cannot add more than the available inventory.')
          return currentCart
        }

        return currentCart.map((item) =>
            item.product.productId === product.productId
                ? { ...item, quantity: item.quantity + 1 }
                : item,
        )
      }

      return [...currentCart, { product, quantity: 1 }]
    })
  }

  function updateQuantity(productId: number, quantity: number) {
    setError('')
    setOrderConfirmation(null)

    const product = products.find(
        (item) => item.productId === productId,
    )

    if (!product) return

    if (quantity < 1) {
      setQuantityInputs((current) => ({
        ...current,
        [productId]: String(
            cart.find((item) => item.product.productId === productId)?.quantity ?? 1,
        ),
      }))
      return
    }

    if (quantity > product.quantity) {
      setError(`Only ${product.quantity} units are currently available.`)

      setQuantityInputs((current) => ({
        ...current,
        [productId]: String(
            cart.find((item) => item.product.productId === productId)?.quantity ?? 1,
        ),
      }))
      return
    }

    setCart((currentCart) =>
        currentCart.map((item) =>
            item.product.productId === productId
                ? { ...item, quantity }
                : item,
        ),
    )

    setQuantityInputs((current) => ({
      ...current,
      [productId]: String(quantity),
    }))
  }

  function handleQuantityChange(
      productId: number,
      value: string,
  ) {
    setQuantityInputs((current) => ({
      ...current,
      [productId]: value,
    }))
  }

  function handleQuantityBlur(
      productId: number,
      currentQuantity: number,
  ) {
    const value = quantityInputs[productId]

    if (value === undefined || value.trim() === '') {
      setQuantityInputs((current) => ({
        ...current,
        [productId]: String(currentQuantity),
      }))
      return
    }

    const quantity = Number(value)

    if (!Number.isInteger(quantity) || quantity < 1) {
      setError('Please enter a valid quantity of at least 1.')

      setQuantityInputs((current) => ({
        ...current,
        [productId]: String(currentQuantity),
      }))
      return
    }

    updateQuantity(productId, quantity)
  }

  function removeFromCart(productId: number) {
    setCart((currentCart) =>
        currentCart.filter(
            (item) => item.product.productId !== productId,
        ),
    )
    setOrderConfirmation(null)
  }

  async function handleCheckout() {
    setError('')
    setSuccess('')
    setOrderConfirmation(null)

    if (customerId === null) {
      setError(
          'Checkout is available only to accounts linked to a customer record. Please sign in with your customer account.',
      )
      return
    }

    if (!authorization || cart.length === 0) {
      setError('Your shopping cart is empty.')
      return
    }

    const invalidItem = cart.find(
        (item) => item.quantity > item.product.quantity || item.quantity < 1,)

    if (invalidItem) {
      setError(
          `The requested quantity for ${invalidItem.product.productName} is no longer available.`,
      )
      return
    }

    setCheckingOut(true)

    try {
      const result = await submitCheckout(
          {
            customerId,
            paymentMethod,
            items: cart.map((item) => ({
              productId: item.product.productId,
              quantity: item.quantity,
            })),
          },
          authorization,
      )

      setOrderConfirmation(result)
      setCart([])
      setSuccess('Your order was successfully completed.')

      const refreshedProducts = await getProducts(authorization)
      setProducts(refreshedProducts)
    } catch (err) {
      if (err instanceof ApiError) {
        setError(err.message)
      } else {
        setError(
            'Checkout could not be completed. Please check the server connection.',
        )
      }
    } finally {
      setCheckingOut(false)
    }
  }

  return (
      <>
        <Navbar bg="dark" variant="dark" expand="lg">
          <Container>
            <Navbar.Brand>
              Transactional E-Commerce
            </Navbar.Brand>

            {authorization && (
                <div className="d-flex align-items-center gap-3">
              <span className="text-white">
                Welcome, {authenticatedUsername}
              </span>

                  <Button
                      variant="outline-light"
                      size="sm"
                      onClick={handleLogout}
                  >
                    Logout
                  </Button>
                </div>
            )}
          </Container>
        </Navbar>

        <main className="app-main">
          <Container className="py-5">
            {restoringSession ? (
                <div className="text-center py-5">
                  <Spinner animation="border" className="me-2" />
                  Restoring your session...
                </div>
            ) : !authorization ? (
                <Row className="justify-content-center">
                  <Col xs={12} sm={10} md={7} lg={5}>
                    <Card className="shadow-sm">
                      <Card.Body className="p-4">
                        <h2 className="text-center mb-2">
                          Welcome Back
                        </h2>

                        <p className="text-center text-muted mb-4">
                          Sign in to access the product catalogue.
                        </p>

                        {error && (
                            <Alert variant="danger">{error}</Alert>
                        )}

                        <Form onSubmit={handleLogin}>
                          <Form.Group className="mb-3">
                            <Form.Label>Username</Form.Label>
                            <Form.Control
                                type="text"
                                value={username}
                                onChange={(event) =>
                                    setUsername(event.target.value)
                                }
                                autoComplete="username"
                                required
                            />
                          </Form.Group>

                          <Form.Group className="mb-4">
                            <Form.Label>Password</Form.Label>
                            <Form.Control
                                type="password"
                                value={password}
                                onChange={(event) =>
                                    setPassword(event.target.value)
                                }
                                autoComplete="current-password"
                                required
                            />
                          </Form.Group>

                          <Button
                              type="submit"
                              className="w-100"
                              disabled={loading}
                          >
                            {loading ? (
                                <>
                                  <Spinner
                                      size="sm"
                                      animation="border"
                                      className="me-2"
                                  />
                                  Signing in...
                                </>
                            ) : (
                                'Sign In'
                            )}
                          </Button>
                        </Form>
                      </Card.Body>
                    </Card>
                  </Col>
                </Row>
            ) : (
                <>
                  {error && (
                      <Alert variant="danger" dismissible onClose={() => setError('')}>
                        {error}
                      </Alert>
                  )}

                  {success && (
                      <Alert variant="success">
                        {success}
                      </Alert>
                  )}

                  {orderConfirmation && (
                      <Card className="mb-4 border-success shadow-sm">
                        <Card.Body>
                          <h3 className="text-success">
                            Order Confirmed!
                          </h3>

                          <p>
                            Order number: <strong>{orderConfirmation.orderId}</strong>
                          </p>
                          <p>
                            Order status: {orderConfirmation.orderStatus}
                          </p>
                          <p>
                            Payment status: {orderConfirmation.paymentStatus}
                          </p>
                          <p>
                            Transaction reference:{' '}
                            {orderConfirmation.transactionReference}
                          </p>

                          <hr />

                          <h5>Order Summary</h5>

                          <p>
                            Subtotal:{' '}
                            <strong>
                              ${Number(orderConfirmation.subtotal).toFixed(2)}
                            </strong>
                          </p>

                          <p>
                            GST (5%):{' '}
                            <strong>
                              ${Number(orderConfirmation.gstAmount).toFixed(2)}
                            </strong>
                          </p>

                          <p>
                            QST (9.975%):{' '}
                            <strong>
                              ${Number(orderConfirmation.qstAmount).toFixed(2)}
                            </strong>
                          </p>

                          <hr />

                          <h4>
                            Total paid:{' '}
                            ${Number(orderConfirmation.total).toFixed(2)}
                          </h4>
                        </Card.Body>
                      </Card>
                  )}

                  <div className="mb-4">
                    <h1>Product Catalogue</h1>
                    <p className="text-muted">
                      Browse products and add them to your shopping cart.
                    </p>
                  </div>

                  <Row className="g-4 mb-5">
                    {products.map((product) => (
                        <Col
                            key={product.productId}
                            xs={12}
                            sm={6}
                            lg={4}
                            xl={3}
                        >
                          <Card className="h-100 shadow-sm product-card">
                            <Card.Body>
                              <Card.Title>
                                {product.productName}
                              </Card.Title>

                              <Card.Subtitle className="mb-3 text-muted">
                                SKU: {product.sku}
                              </Card.Subtitle>

                              <Card.Text>
                                {product.description ||
                                    'No description available.'}
                              </Card.Text>

                              <h4 className="text-primary">
                                ${Number(product.price).toFixed(2)}
                              </h4>

                              <p className="mb-1">
                                Available: {product.quantity}
                              </p>

                              <Badge
                                  bg={
                                    product.quantity > 0 &&
                                    product.productStatus !== 'OUT_OF_STOCK'
                                        ? 'success'
                                        : 'danger'
                                  }
                              >
                                {product.productStatus}
                              </Badge>
                            </Card.Body>

                            <Card.Footer className="bg-white border-0">
                              <Button
                                  className="w-100"
                                  disabled={
                                      product.quantity <= 0 ||
                                      product.productStatus === 'OUT_OF_STOCK'
                                  }
                                  onClick={() => addToCart(product)}
                              >
                                Add to Cart
                              </Button>
                            </Card.Footer>
                          </Card>
                        </Col>
                    ))}
                  </Row>

                  <Card className="shadow-sm mb-4">
                    <Card.Body>
                      <h2 className="mb-4">
                        Shopping Cart
                        <Badge bg="primary" className="ms-2">
                          {cart.reduce(
                              (sum, item) => sum + item.quantity,
                              0,
                          )}
                        </Badge>
                      </h2>

                      {cart.length === 0 ? (
                          <Alert variant="info">
                            Your shopping cart is empty.
                          </Alert>
                      ) : (
                          <>
                            <Table responsive striped bordered hover>
                              <thead>
                              <tr>
                                <th>Product</th>
                                <th>Unit Price</th>
                                <th>Quantity</th>
                                <th>Line Total</th>
                                <th>Action</th>
                              </tr>
                              </thead>

                              <tbody>
                              {cart.map((item) => (
                                  <tr key={item.product.productId}>
                                    <td>{item.product.productName}</td>

                                    <td>
                                      ${Number(item.product.price).toFixed(2)}
                                    </td>

                                    <td>
                                      <Form.Control
                                          type="number"
                                          min="1"
                                          max={item.product.quantity}
                                          step="1"
                                          value={
                                              quantityInputs[item.product.productId] ??
                                              String(item.quantity)
                                          }
                                          onChange={(event) =>
                                              handleQuantityChange(
                                                  item.product.productId,
                                                  event.target.value,
                                              )
                                          }
                                          onBlur={() =>
                                              handleQuantityBlur(
                                                  item.product.productId,
                                                  item.quantity,
                                              )
                                          }
                                          style={{ width: '85px' }}
                                      />
                                    </td>

                                    <td>
                                      $
                                      {(
                                          Number(item.product.price) *
                                          item.quantity
                                      ).toFixed(2)}
                                    </td>

                                    <td>
                                      <Button
                                          size="sm"
                                          variant="danger"
                                          onClick={() =>
                                              removeFromCart(item.product.productId)
                                          }
                                      >
                                        Remove
                                      </Button>
                                    </td>
                                  </tr>
                              ))}
                              </tbody>
                            </Table>

                            <Row className="justify-content-end">
                              <Col xs={12} md={6} lg={4}>
                                <div className="cart-summary">
                                  <p>
                                    Subtotal:
                                    <strong>${subtotal.toFixed(2)}</strong>
                                  </p>

                                  <p>
                                    GST (5%):
                                    <strong>${gst.toFixed(2)}</strong>
                                  </p>

                                  <p>
                                    QST (9.975%):
                                    <strong>${qst.toFixed(2)}</strong>
                                  </p>

                                  <hr />

                                  <h4>
                                    Total:
                                    <strong>${total.toFixed(2)}</strong>
                                  </h4>

                                  <Form.Group className="my-3">
                                    <Form.Label>Payment Method</Form.Label>
                                    <Form.Select
                                        value={paymentMethod}
                                        onChange={(event) =>
                                            setPaymentMethod(
                                                event.target.value as PaymentMethod,
                                            )
                                        }
                                    >
                                      <option value="CREDIT_CARD">
                                        Credit Card
                                      </option>
                                      <option value="BANK_TRANSFER">
                                        Bank Transfer
                                      </option>
                                    </Form.Select>
                                  </Form.Group>

                                  {customerId === null && (
                                      <Alert variant="warning">
                                        Checkout requires a customer-linked account.
                                      </Alert>
                                  )}

                                  <Button
                                      variant="success"
                                      className="w-100"
                                      disabled={
                                          checkingOut ||
                                          cart.length === 0 ||
                                          customerId === null
                                      }
                                      onClick={handleCheckout}
                                  >
                                    {checkingOut ? (
                                        <>
                                          <Spinner
                                              size="sm"
                                              animation="border"
                                              className="me-2"
                                          />
                                          Processing Order...
                                        </>
                                    ) : (
                                        'Place Order'
                                    )}
                                  </Button>
                                </div>
                              </Col>
                            </Row>
                          </>
                      )}
                    </Card.Body>
                  </Card>
                </>
            )}
          </Container>
        </main>
      </>
  )
}

export default App