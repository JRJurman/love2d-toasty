local chalkTouchInstructionsAsset = love.graphics.newImage('Assets/chalk_touch_instructions.png')

function drawChalkTouchInstructions(x, y)
	love.graphics.setColor(1,1,1)
	love.graphics.draw(chalkTouchInstructionsAsset, x, y, 0, 1)
end
